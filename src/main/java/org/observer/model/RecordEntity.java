package org.observer.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "record")
public class RecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int value;

    private int timeSpan;

    @ManyToOne
    @JoinColumn(name = "sensor_id")
    private SensorEntity sensorEntity;

    @ManyToOne
    @JoinColumn(name = "chart_id")
    private ChartEntity chartEntity;

    @ManyToOne
    @JoinColumn(name = "measurement_id")
    private MeasurementEntity measurementEntity;

}
