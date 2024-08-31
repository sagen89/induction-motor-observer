package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ElectricMachineType {
    INDUCTION("Induction"),
    SYNCHRONOUS("Synchronous"),
    BRUSHED("Brushed"),
    BRUSHLESS(" Brushless");

    private final String displayValue;
}
