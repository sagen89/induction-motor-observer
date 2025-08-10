package org.observer.services;

import jakarta.validation.Valid;
import org.observer.dto.predict.PredictResponse;
import org.observer.dto.predict.PredictTime;
import org.observer.dto.predict.TargetSeriesData;

public interface PredictServices {

    PredictResponse getPredictResponse();

    boolean initializePredictServices(int id, String baseUrl);

    void executePrediction(PredictTime predictTime);

    void stackSeriesData(TargetSeriesData targetSeriesData);

}
