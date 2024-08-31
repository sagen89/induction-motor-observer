package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum SensorType {

    CURRENT_SENSOR("Current sensor"),
    VOLTAGE_SENSOR("Voltage sensor"),
    RPM_SENSOR("RPM sensor");

    private final String displayValue;

}
