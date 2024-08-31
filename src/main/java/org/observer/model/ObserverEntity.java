package org.observer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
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
    @Column(columnDefinition = "ENUM('I_A', 'I_B', 'I_C') not null")
    private MeasuringVariableType measuringVariableType;

    @ManyToOne
    @JoinColumn(name = "monitoring_system_id")
    private MonitoringSystemEntity monitoringSystemEntity;
}
