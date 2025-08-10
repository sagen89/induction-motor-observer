package org.observer.services;

import lombok.Getter;
import org.apache.commons.math3.analysis.UnivariateFunction;
import org.apache.commons.math3.analysis.interpolation.SplineInterpolator;
import org.apache.commons.math3.exception.NonMonotonicSequenceException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.model.*;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Scope(value = "singleton")
public class RecordsHandler {

    private final static double COEFFICIENT_OF_INTEGER_VALUES_TO_VOLTAGES = 3.287 / 1024;  // volts per unit

    private final static int AMOUNT_OF_AXES = 2;

    private final static int AMOUNT_OF_COLUMNS_IN_PREDICT_DATA = 4;

    private final Logger logger = LogManager.getLogger(RecordsHandler.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private RecordEntity[][] records;

    private List<ObserverEntity> observers;

    private int amountOfCharts;

    private int amountOfRecordsPerChart;
    
    private int amountOfRowsInInterpolatedLineCharts;

    @Getter
    private double[][][] charts;

    private UnivariateFunction[] interpolateFunctions;
    @Getter
    private int amountOfColumnsInInterpolatedLineCharts;


    private double[][] interpolatedLineCharts;

    int amountOfRowsInGoogleLineCharts;

    int amountOfColumnsInGoogleLineCharts;

    private Object[][] googleLineCharts;

    private Object[][] seriesDataOfPredictor;

    public void setDataForConversion(RecordEntity[][] records,
                                     List<ObserverEntity> observerSortedByArduinoPins)
                                    throws NonMonotonicSequenceException {

        this.records = records;
        this.observers = observerSortedByArduinoPins;

        amountOfCharts =  observers.size();
        amountOfRecordsPerChart = records[0].length;

        amountOfRowsInInterpolatedLineCharts =  (amountOfRecordsPerChart - 2) * amountOfCharts;
        amountOfColumnsInInterpolatedLineCharts = amountOfCharts * 2 + 1;

        amountOfRowsInGoogleLineCharts = amountOfRowsInInterpolatedLineCharts + 1;
        amountOfColumnsInGoogleLineCharts = amountOfCharts + 1;

        charts = new double[amountOfCharts][AMOUNT_OF_AXES][amountOfRecordsPerChart];
        interpolatedLineCharts =
                new double[amountOfRowsInInterpolatedLineCharts][amountOfColumnsInInterpolatedLineCharts];
        googleLineCharts = new Object[amountOfRowsInGoogleLineCharts][amountOfColumnsInGoogleLineCharts];

        seriesDataOfPredictor = new Object[amountOfRecordsPerChart * amountOfCharts][AMOUNT_OF_COLUMNS_IN_PREDICT_DATA];

    }

    public void performConversion(Date date) {
        recordsToCharts();

        if (date != null) {
            chartsToSeriesDataOfPredictor(date);
        }
        try {
            calculateInterpolateChartsFunctions();
            chartsToInterpolatedLineCharts();
            interpolatedLineChartsToGoogleLineCharts();
        } catch (NonMonotonicSequenceException ex) {
            googleLineCharts = new Object[1][1];

            logger.error("When calculating the interpolating function error occurred: {}",
                    ex.toString());
        }

    }

    public void performConversion() {
        performConversion(null);
    }

    public Object[][] getGoogleLineCharts() {
        return copy2dArray(googleLineCharts);
    }

    public Object[][] getSeriesDataOfPredictor() {
        return copy2dArray(seriesDataOfPredictor);
    }



    private void recordsToCharts() {

        for (int i = 0; i < amountOfCharts; i++) {
            double gain =  (observers.get(i).getArduinoPinsType() == ArduinoPinsType.ANALOG) ?
                    COEFFICIENT_OF_INTEGER_VALUES_TO_VOLTAGES : 1;
            for (int j = 0; j < amountOfRecordsPerChart; j++) {
                double microToMilliSec = records[i][j].getPeriod() / 1000.0;
                charts[i][0][j] = (j == 0)? microToMilliSec : (charts[i][0][j-1] + microToMilliSec);
                charts[i][1][j] = records[i][j].getValue() * gain;
//                charts[i][1][j] = 2.5 + Math.sqrt(2) * Math.sin(100 * Math.PI * charts[i][0][j]/1000.0 - i * 45 * Math.PI / 180 );
            }
        }

        logger.info(historyMarker, " Records have been converted into charts");
//        for (int i = 0; i < amountOfCharts; i++) {
//            logger.info(Arrays.deepToString(charts[i]));
//        }
    }

    private void calculateInterpolateChartsFunctions() throws NonMonotonicSequenceException {
        interpolateFunctions  = new UnivariateFunction[amountOfCharts];
        for (int i = 0; i < amountOfCharts; i++) {
            interpolateFunctions[i] = new SplineInterpolator().interpolate(charts[i][0], charts[i][1]);
            logger.info(historyMarker, " Interpolate chart function is calculated: {}", interpolateFunctions[i].toString());
        }
    }

    private void chartsToInterpolatedLineCharts() {
        double t0 = charts[0][0][1];                                    // milli s
        int rowNumber = 0;

        for (int i = 1; i < (amountOfRecordsPerChart - 1); i++) {
            for (int j = 0; j < amountOfCharts; j++) {
                fillRowOfInterpolatedLineCharts(rowNumber, i, j, t0);
                rowNumber++;
            }
        }

        logger.info(historyMarker, " Charts have been converted into interpolated line charts.");
    }

    private void fillRowOfInterpolatedLineCharts(int rowNumber, int recordNumber, int chartNumber, double t0) {
        interpolatedLineCharts[rowNumber][0] = charts[chartNumber][0][recordNumber] - t0;
        for (int j = 1; j < amountOfColumnsInInterpolatedLineCharts; j++) {
            if (j < (amountOfColumnsInInterpolatedLineCharts - amountOfCharts)) {
                interpolatedLineCharts[rowNumber][j] = interpolateFunctions[j - 1]
                        .value(charts[chartNumber][0][recordNumber]);
            } else if (j == (chartNumber + amountOfCharts + 1)) {
                interpolatedLineCharts[rowNumber][j] = charts[chartNumber][1][recordNumber];
            }
        }

    }

    private void interpolatedLineChartsToGoogleLineCharts() {

        fillHeaderOfInterpolatedLineCharts(googleLineCharts[0]);

        for (int i = 1; i < (amountOfRowsInGoogleLineCharts); i++) {
            googleLineCharts[i] = Arrays.stream(Arrays.copyOfRange(interpolatedLineCharts[i-1],
                    0, amountOfColumnsInGoogleLineCharts)).mapToObj(d -> (Object) d).toArray();
        }

        logger.info(historyMarker, " Line charts converted into google line charts.");
    }

    private Object[] fillHeaderOfInterpolatedLineCharts(Object[] header) {
        for (int j = 0; j < (header.length); j++){
            if (j < amountOfColumnsInGoogleLineCharts) {
                header[j] = (j == 0)? "time,_ms": getColumnName(j).concat("_(interpolated)");
            } else {
                logger.info(historyMarker, "valid: j={}, amount={}", j, amountOfColumnsInGoogleLineCharts);
                header[j] = getColumnName(j-amountOfColumnsInGoogleLineCharts + 1);
            }
        }
        return header;
    }

    private String getColumnName(int j) {
        ObserverEntity observer = observers.get(j-1);
        return observer.getArduinoPinsType().getOutputSignal()
                .concat(observer.getMeasuringVariableType().getPhase());
    }

    private void chartsToSeriesDataOfPredictor(Date id) {
        int rowNumber = 0;
        for (int chart = 0; chart < amountOfCharts; chart++) {
            for (int i = 0; i < amountOfRecordsPerChart; i++) {
                seriesDataOfPredictor[rowNumber][0] = id;
                seriesDataOfPredictor[rowNumber][1] = observers.get(chart).getMeasuringVariableType().getDisplayValue();
                seriesDataOfPredictor[rowNumber][2] = charts[chart][0][i];
                seriesDataOfPredictor[rowNumber][3] = charts[chart][1][i];
                rowNumber++;
            }
        }
        logger.info(historyMarker, " Line charts converted into series data of predictor");
    }

    public class InterpolatedLineChartsWithHeader {

        private Object[] header;
        private double[][] chart;

        public InterpolatedLineChartsWithHeader() {
            this.header = fillHeaderOfInterpolatedLineCharts(new Object[amountOfColumnsInInterpolatedLineCharts]);
            this.chart = copy2dArray(interpolatedLineCharts);
        }

        public Object[] getHeader() {
            return header;
        }

        public double[][] getChart() {
            return chart;
        }
    }

    public double calculateRMS(double[] values, double gain, double scale) {
        return Math.sqrt(Arrays.stream(values)
                .map(v -> Math.pow(v*gain*scale, 2)).average().getAsDouble());
    }

    public double calculateRMS(int indexOfObserver) {
        SensorEntity sensor = observers.get(indexOfObserver).getId().getSensorEntity();
        double RMSpow2 = Arrays.stream(charts[indexOfObserver][1])
                .map(val -> Math.pow((val-sensor.getOffset())*sensor.getScale(), 2))
                .average().getAsDouble();

        return Math.sqrt(RMSpow2);
    }

    public HashMap<String, Double> calculatePowerAndShiftAngle(double frequency, int indexOfObserverU, int indexOfObserverI) {

        SensorEntity sensor1 = observers.get(indexOfObserverU).getId().getSensorEntity();
        SensorEntity sensor2 = observers.get(indexOfObserverI).getId().getSensorEntity();
        logger.info(historyMarker, "sensor1: {}, sensor2: {}", sensor1.getName(), sensor2.getName());

        double sumSignal1xSignal2 = 0;
        double sumSignal1xCos = 0;
        double sumSignal2xCos = 0;
        double sumSignal1xSin = 0;
        double sumSignal2xSin = 0;

        for (int i = 0; i < amountOfRowsInInterpolatedLineCharts; i++) {
            double sig1 = interpolatedLineCharts[i][indexOfObserverU + 1] - sensor1.getOffset();
            double sig2 = interpolatedLineCharts[i][indexOfObserverI + 1] - sensor2.getOffset();
            double w = 2 * Math.PI * frequency;
            double t = interpolatedLineCharts[i][0]/1000;
            double cos = Math.cos(w * t);
            double sin = Math.sin(w * t);

            sumSignal1xSignal2 += sig1 * sig2;
            sumSignal1xCos += sig1 * cos;
            sumSignal2xCos += sig2 * cos;
            sumSignal1xSin += sig1 * sin;
            sumSignal2xSin += sig2 * sin;

        }

        double power = sumSignal1xSignal2 * sensor1.getScale() * sensor2.getScale() / amountOfRowsInInterpolatedLineCharts;

        double a1Sig1 = sumToAm(sensor1.getScale(),  amountOfRowsInInterpolatedLineCharts, sumSignal1xCos);
        double b1Sig1 = sumToAm(sensor1.getScale(),  amountOfRowsInInterpolatedLineCharts, sumSignal1xSin);
        double a1Sig2 = sumToAm(sensor2.getScale(),  amountOfRowsInInterpolatedLineCharts, sumSignal2xCos);
        double b1Sig2 = sumToAm(sensor2.getScale(),  amountOfRowsInInterpolatedLineCharts, sumSignal2xSin);

        double psiSig1 = calculateAngle(a1Sig1, b1Sig1);
        double psiSig2 = calculateAngle(a1Sig2, b1Sig2);
        double shiftAngle = psiSig1 - psiSig2;

        double power1 = 0.5 * calculateAm(a1Sig1, b1Sig1) * calculateAm(a1Sig2, b1Sig2) * Math.cos(shiftAngle);

        double U = 1/ Math.sqrt(2) * calculateAm(a1Sig1, b1Sig1);
        logger.info(historyMarker, "power: {}, shiftAngle: {}, U: {}", power, (shiftAngle * 180 / Math.PI), U);
        return new HashMap<>(){{put("power", power); put("shiftAngle", (shiftAngle * 180 / Math.PI)); put("power1", power1);}};
    }

    private double sumToAm(double scale, int count, double sum) {
        return 2 * sum / count * scale;
    }

    private double calculateAngle(double an, double bn) {
        return Math.PI/2 - Math.atan2(bn, an);
    }

    private double calculateAm( double an, double bn) {
        return Math.sqrt(Math.pow(an, 2) + Math.pow(bn, 2));
    }

    private double[][] copy2dArray(double[][] source) {
        double[][] copy = new double[source.length][];

        for (int i = 0; i < source.length; ++i) {
            copy[i] = new double[source[i].length];
            System.arraycopy(source[i], 0, copy[i], 0, copy[i].length);
        }

        return copy;
    }

    private Object[][] copy2dArray(Object[][] source) {
        Object[][] copy = new Object[source.length][];

        for (int i = 0; i < source.length; ++i) {
            copy[i] = new Object[source[i].length];
            System.arraycopy(source[i], 0, copy[i], 0, copy[i].length);
        }

        return copy;
    }


}
