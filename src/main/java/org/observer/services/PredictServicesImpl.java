package org.observer.services;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.dto.predict.PredictRequestBody;
import org.observer.dto.predict.PredictResponse;
import org.observer.dto.predict.PredictTime;
import org.observer.dto.predict.TargetSeriesData;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class PredictServicesImpl implements PredictServices {

    private final Logger logger = LogManager.getLogger(PredictServicesImpl.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final Predictor predictor;

    private final RecipientOfCharts recipientOfCharts;

    private final CSVWriter writer;

    private double probabilityOfMotorFault;

    int stacked = 0;

    PredictTime predictTime ;

    @Override
    public PredictResponse getPredictResponse() {
        PredictResponse response = new PredictResponse();

        response.setProbabilityOfMotorFault(probabilityOfMotorFault);

        response.setStacked(stacked);

        response.setGoogleLineChartsData(recipientOfCharts.getGoogleLineCharts(predictTime));

        logger.info(historyMarker,"get: {}", response );

        return response;
    }

    @Override
    public boolean initializePredictServices(int id, String baseUrl) {

        predictTime = new PredictTime();
        predictTime.setScanTime(0.);
        probabilityOfMotorFault = -1.0;
        stacked = 0;

        return recipientOfCharts.setObserversByMonitoringSystemEntity(id) &&
                (baseUrl == null ? predictor.status() : predictor.status(baseUrl));
    }

    @Override
    public void executePrediction(PredictTime predictTime) {

        this.predictTime = predictTime;

        recipientOfCharts.getGoogleLineCharts(predictTime, true);

        PredictRequestBody body = new PredictRequestBody();
        body.setPredictData(recipientOfCharts.getSeriesDataForPrediction());

        probabilityOfMotorFault = predictor.predict(body);

        logger.info(historyMarker, "get prediction {}", probabilityOfMotorFault);

    }

    @Override
    public void stackSeriesData(TargetSeriesData targetSeriesData) {

        predictTime.setId(new Date());
        executePrediction(predictTime);

        if (probabilityOfMotorFault != -1.0) {
            targetSeriesData.setId(predictTime.getId());
            targetSeriesData.setPred(probabilityOfMotorFault);

            logger.info(historyMarker, "target Series Data {} is filled in", targetSeriesData);

            stacked = writer
                    .stackDataToFilesOfPredictiveAndTargetDataFrame(recipientOfCharts.getSeriesDataForPrediction(),
                            targetSeriesData.to2dArray()) ? 1 : -1;

            logger.info(historyMarker, "Stack series data: {}", stacked);
        } else {
            stacked = -1;
            logger.info(historyMarker, "Stack series data is failed. Probability of motor fault = -1");
        }
    }


}
