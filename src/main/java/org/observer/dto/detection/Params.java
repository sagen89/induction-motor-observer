package org.observer.dto.detection;

import lombok.Data;

import java.util.Map;

@Data
public class Params {

    private Map<String, Double> rms;

    private Map<String, Double> max;

    private double f;

}
