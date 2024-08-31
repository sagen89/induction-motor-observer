package org.observer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

@Setter
@Getter
@ToString
@Entity
@Table(name = "sensor")
public class SensorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Size(min = 1, max = 255, message = "Sensor's name cannot contain less than one character")
    @Column(columnDefinition = "VARCHAR(255)")
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('CURRENT_SENSOR', 'VOLTAGE_SENSOR', 'RPM_SENSOR') not null")
    private SensorType sensorType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('BYTE', 'INT', 'LONG', 'FLOAT', 'DOUBLE', 'INT64' ) not null")
    private SensorSignalType signalType;

    @Size(min = 1, max = 6, message = "name of pins cannot contain less than one character")
    @Column(columnDefinition = "VARCHAR(255)")
    private String arduinoPins;

    private Integer offset;

    private Double scale;

    @OneToMany(cascade = {CascadeType.REMOVE}, fetch = FetchType.LAZY, mappedBy = "sensorEntity")
    private Set<RecordEntity> recordEntitySet;

}
