package org.observer.dto.detection;

import lombok.Data;

@Data
public class Prediction {

    private final String[] kz = new String[]{"нет КЗ", "5%", "10%", "15%"};

    private double[] values;

    private String answer;



}
