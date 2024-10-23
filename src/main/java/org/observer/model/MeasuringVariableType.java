package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum MeasuringVariableType {

    VOLTAGE_REFERENCE("voltage reference"),
    I_A("ia"),
    I_B("ib"),
    I_C("ic");

    private final String displayValue;
}
