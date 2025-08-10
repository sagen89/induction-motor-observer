package org.observer.services;

import org.apache.commons.math3.analysis.UnivariateFunction;
import org.apache.commons.math3.analysis.interpolation.SplineInterpolator;
import org.apache.commons.math3.exception.NonMonotonicSequenceException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.dto.detection.*;
import org.observer.dto.predict.PredictRequestBody;
import org.observer.dto.predict.PredictTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DetectionServiceImpl implements DetectionService{

    private final Logger logger = LogManager.getLogger(DetectionServiceImpl.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final Predictor predictor;

    private final RecipientOfCharts recipientOfCharts;

    private final PredictTime predictTime;

    private Map<String, Double> kindOfValueAndScaleMap;

    @Autowired
    public DetectionServiceImpl(Predictor predictor, RecipientOfCharts recipientOfCharts) {
        this.predictor = predictor;
        this.recipientOfCharts = recipientOfCharts;
        this.predictTime = new PredictTime();
        predictTime.setScanTime(250.);
    }

    @Override
    public DetectionResponse getResponse() {

        DetectionResponse response = new DetectionResponse();

        response.setGoogleLineChartsData(
                Arrays.stream(recipientOfCharts.getGoogleLineCharts(predictTime, true))
                        .filter(this::filterByTime)
                        .collect(Collectors.toList())
                        .toArray(new Object[0][])
        );

        PredictRequestBody body = new PredictRequestBody();
        body.setPredictData(recipientOfCharts.getSeriesDataForPrediction());

        BodyOfResponseFromPredictor bodyOfResponse = predictor.detection(body);
        logger.info(historyMarker, "RMS from predictor: {}", bodyOfResponse.getParams().getRms().values());
        logger.info(historyMarker, "Max values from predictor: {}", bodyOfResponse.getParams().getMax().values());

        response.setGoogleDonutCharts(predictionToDonutChart(bodyOfResponse.getPrediction()));

        response.setAnswer(bodyOfResponse.getPrediction().getAnswer());

        response.setFrequency(String.valueOf(bodyOfResponse.getParams().getF()));

        Object[][] lineCharts = normDataToLineChart(bodyOfResponse.getNorm_data(), bodyOfResponse.getParams());
        response.setGoogleLineChartsNormData(lineCharts);

        return response;
    }

    private boolean filterByTime(Object[] row) {
        Object time = row[0];
        if (time.getClass() == String.class) {
            return true;
        } else {
            return (double) row[0] < 200;
        }
    }

    @Override
    public boolean initializeDetectionServices(int id, String baseUrl) {
        boolean initialize = recipientOfCharts.setObserversByMonitoringSystemEntity(id) &&
                (baseUrl == null ? predictor.status() : predictor.status(baseUrl));
        if (!initialize) {
            return false;
        }
        kindOfValueAndScaleMap = recipientOfCharts.getKindOfValueAndScaleMap();
        logger.info(historyMarker, "Get display value and scale: {}, {} ",
                kindOfValueAndScaleMap.keySet(), kindOfValueAndScaleMap.values());
        return true;
    }

    private Object[][] normDataToLineChart(NormData normData, Params params) {
        String[] kindOfValues = normData.getKind();
        double[][] times = normData.getTime();
        double[][] values = normData.getValue();

        int amountOfColumn = 1 + kindOfValues.length;
        int amountOfRows = 1 + Arrays.stream(times).mapToInt(time -> time.length).sum() - 2;

        Object[][] data = new Object[amountOfRows][amountOfColumn];
        fillFirstRow(data, kindOfValues, values, params.getMax());

        double t = times[0][1];
        double tEnd = times[0][times[0].length - 1];
        double T = (tEnd - t) / amountOfRows;
        T = Math.ceil(T*1000) / 1000;

        UnivariateFunction[] interpolateFunctions;
        try {
            interpolateFunctions = calculateInterpolateChartsFunctions(times, values);
        } catch (NonMonotonicSequenceException ex) {
            logger.error("When calculating the interpolating function error occurred: {}",
                    ex.toString());
            return new Object[1][1];

        }

        for (int i = 1; i < amountOfRows; i++) {
            data[i][0] = t;

            for (int j = 0; j < values.length; j++){
                data[i][j + 1] = interpolateFunctions[j].value(t);
            }
            t += T;
            t = (t < tEnd) ? t : tEnd;
        }
        return data;
    }

    private UnivariateFunction[] calculateInterpolateChartsFunctions(double[][] times, double[][] values)
            throws NonMonotonicSequenceException {
        int amountOfFunctions = times.length;
        UnivariateFunction[] interpolateFunctions  = new UnivariateFunction[amountOfFunctions];
        for (int i = 0; i < amountOfFunctions; i++) {
            interpolateFunctions[i] = new SplineInterpolator().interpolate(times[i], values[i]);
            logger.info(historyMarker, " Interpolate chart function is calculated: {}",
                    interpolateFunctions[i].toString());
        }
        return interpolateFunctions;
    }

    private void fillFirstRow(Object[][] data, String[] kindOfValues, double[][] values, Map<String, Double> max) {

        data[0][0] = "time, ms";
        for (int j = 0; j < kindOfValues.length; j++) {
            String kindOfValue = kindOfValues[j];
            if (max.containsKey(kindOfValue)) {
                double scale = kindOfValueAndScaleMap.getOrDefault(kindOfValue, 0.);
                data[0][j+1] = kindOfValue +
                        "(" + recipientOfCharts.getRMS(kindOfValue, values[j], max.get(kindOfValue), scale) + ")";
            } else {
                data[0][j+1] = kindOfValue;
            }

        }
    }

    private Object[][] predictionToDonutChart(Prediction prediction) {
        String[] ITSC = prediction.getKz();
        double[] values = prediction.getValues();
        int amountOfRows = prediction.getKz().length + 1;

        Object[][] data = new Object[amountOfRows][];
        data[0] = new Object[]{"ITSC", "value"};
        for (int i = 1; i < amountOfRows; i++) {
            data[i] = new Object[] {ITSC[i-1], values[i-1]};
        }

        return data;

    }
}
