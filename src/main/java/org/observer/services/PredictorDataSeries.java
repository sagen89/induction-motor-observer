package org.observer.services;

import lombok.Data;

import java.util.Date;

@Data
public class PredictorDataSeries {

    private Date id;

    private String kind;

    double time;

    double value;

    private double kz;

}
