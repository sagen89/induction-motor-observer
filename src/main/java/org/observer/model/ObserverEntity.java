package org.observer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "observer")
public class ObserverEntity {

    @EmbeddedId
    private ObserverKey id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('VOLTAGE_REFERENCE', 'I_A', 'I_B', 'I_C', 'U_B') not null")
    private MeasuringVariableType measuringVariableType;

    @Size(min = 1, max = 6, message = "name of pins cannot contain less than one character")
    @Column(columnDefinition = "VARCHAR(255)")
    private String arduinoPins;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('ANALOG', 'DIGITAL') not null")
    private ArduinoPinsType arduinoPinsType;

    @ManyToOne
    @JoinColumn(name = "monitoring_system_id")
    private MonitoringSystemEntity monitoringSystemEntity;

    @Override
    public String toString() {
        return "ObserverEntity{" +
                "number=" + id +
                ", measuringVariableType=" + measuringVariableType +
                ", arduinoPins='" + arduinoPins + '\'' +
                '}';
    }
}
