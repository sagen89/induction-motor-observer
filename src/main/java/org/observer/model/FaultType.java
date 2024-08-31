package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Getter
public enum FaultType {

    STATOR_INTER_TURN_SHORT_CIRCUIT_FAULT("Stator inter-turn short-circuit fault");

    private final String displayValue;

}
