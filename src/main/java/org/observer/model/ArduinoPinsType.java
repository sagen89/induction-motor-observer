package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ArduinoPinsType {
    ANALOG("Analog pin", "u_"),
    DIGITAL("Digital pin", "0 or 1");

    private final String displayValue;

    private final String outputSignal;
}
