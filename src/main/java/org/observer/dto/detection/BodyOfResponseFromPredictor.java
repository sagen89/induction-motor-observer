package org.observer.dto.detection;

import lombok.Data;

@Data
public class BodyOfResponseFromPredictor {

    private Prediction prediction;

    private NormData norm_data;

    private Params params;

}
