package org.observer.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Objects;

@Setter
@Getter
@Entity
@Table(name = "record")
public class RecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private long sequenceNumber;

    private int period;

    private int value;


    @ManyToOne
    @JoinColumn(name = "sensor_id")
    private SensorEntity sensorEntity;

    @ManyToOne
    @JoinColumn(name = "chart_id")
    private ChartEntity chartEntity;

    @ManyToOne
    @JoinColumn(name = "measurement_id")
    private MeasurementEntity measurementEntity;

    @Override
    public String toString() {
        return "RecordEntity{" +
                "number=" + id +
                ", sequenceNumber=" + sequenceNumber +
                ", period=" + period +
                ", value=" + value +
                ", sensorEntity=" + Objects.requireNonNullElse(sensorEntity.getId(), " ") +
                '}';
    }
}
