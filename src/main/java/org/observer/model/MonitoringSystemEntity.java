package org.observer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.util.Set;

@Setter
@Getter
@Entity
@Table(name = "monitoring_system")
public class MonitoringSystemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('STATOR_ITSC', 'STATOR_ITSC_0_DOT_2', 'STATOR_ITSC_0_DOT_15', 'STATOR_ITSC_0_DOT_1', 'STATOR_ITSC_0_DOT_05', 'FAULT_FREE') not null")
    private FaultType faultType;

    @OneToMany(cascade = {CascadeType.REMOVE}, fetch = FetchType.LAZY, mappedBy = "monitoringSystemEntity")
    private Set<ObserverEntity> observerEntitySet;

    @OneToMany(cascade = {CascadeType.REMOVE}, fetch = FetchType.LAZY, mappedBy = "monitoringSystemEntity")
    private Set<ScopeEntity> scopeEntitySet;

    @Override
    public String toString() {
        return "MonitoringSystemEntity{" +
                "number=" + id +
                ", faultType=" + faultType +
                '}';
    }
}
