package org.observer.model;

import jakarta.persistence.*;
import lombok.Getter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Embeddable

public class ObserverKey implements Serializable {

    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "diagnosable_electrical_machine_id")
    private DiagnosableElectricalMachineEntity machineEntity;

    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "sensor_id")
    private SensorEntity sensorEntity;

    public ObserverKey() {}

    public ObserverKey(DiagnosableElectricalMachineEntity machineEntity, SensorEntity sensorEntity) {
        this.machineEntity = machineEntity;
        this.sensorEntity = sensorEntity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ObserverKey that = (ObserverKey) o;
        return machineEntity.equals(that.machineEntity) && sensorEntity.equals(that.sensorEntity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(machineEntity, sensorEntity);
    }

    @Override
    public String toString() {
        return "ObserverKey{" +
                "machineEntity =" + machineEntity.getId() +
                ", sensorEntity =" + sensorEntity.getId() +
                '}';
    }
}
