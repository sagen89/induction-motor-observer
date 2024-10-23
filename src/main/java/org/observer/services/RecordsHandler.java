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

    private final static int AMOUNT_OF_AXES = 2;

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

    @Getter
    private double[][] interpolatedLineCharts;

    int amountOfRowsInGoogleLineCharts;

    int amountOfColumnsInGoogleLineCharts;

    @Getter
    private Object[][] googleLineCharts;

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

    }

    public void performConversion() {

        recordsToCharts();
        calculateInterpolateChartsFunctions();
        chartsToInterpolatedLineCharts();
        interpolatedLineChartsToGoogleLineCharts();
    }

    private void recordsToCharts() {

        for (int i = 0; i < amountOfCharts; i++) {
            SensorEntity sensorEntity = observers.get(i).getId().getSensorEntity();
            for (int j = 0; j < amountOfRecordsPerChart; j++) {
                double microToMilliSec = records[i][j].getPeriod() / 1000.0;
                charts[i][0][j] = (j == 0)? microToMilliSec : (charts[i][0][j-1] + microToMilliSec);
                charts[i][1][j] = (records[i][j].getValue() - sensorEntity.getOffset()) * sensorEntity.getScale();
            }
        }

        logger.info(historyMarker, " Records have been converted into charts");
        for (int i = 0; i < amountOfCharts; i++) {
            logger.info(Arrays.deepToString(charts[i]));
        }
    }

    private void calculateInterpolateChartsFunctions() {
        interpolateFunctions  = new UnivariateFunction[amountOfCharts];
        for (int i = 0; i < amountOfCharts; i++) {
            interpolateFunctions[i] = new SplineInterpolator().interpolate(charts[i][0], charts[i][1]);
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

        logger.info(historyMarker, " Line charts converted into google line charts: {}",
                Arrays.deepToString(googleLineCharts));

    }

    private Object[] fillHeaderOfInterpolatedLineCharts(Object[] header) {
        for (int j = 0; j < (header.length); j++){
            if (j < amountOfColumnsInGoogleLineCharts) {
                header[j] = (j == 0)? "time,_ms": observers
                        .get(j-1).getMeasuringVariableType().getDisplayValue().concat("_(interpolated)");
            } else {
                header[j] = observers.get(j-amountOfColumnsInGoogleLineCharts)
                        .getMeasuringVariableType().getDisplayValue();
            }
        }
        return header;
    }

    public Object[] fillHeaderOfInterpolatedLineCharts() {
        return fillHeaderOfInterpolatedLineCharts(new Object[amountOfColumnsInInterpolatedLineCharts]);
    }

}
