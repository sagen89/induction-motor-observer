package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum MeasuringVariableType {

    VOLTAGE_REFERENCE("voltage reference", "u", ""),
    I_A("ia", "i", "a"),
    I_B("ib", "i", "b"),
    I_C("ic", "i", "c"),
    U_B("ub", "u", "b");

    private final String displayValue;

    private final String variable;

    private final String phase;
}
