package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Getter
public enum FaultType {

    STATOR_ITSC("Stator inter-turn short-circuit fault", 1),
    STATOR_ITSC_0_DOT_2("Stator inter-turn short-circuit fault", 0.2),
    STATOR_ITSC_0_DOT_15("Stator inter-turn short-circuit fault", 0.15),
    STATOR_ITSC_0_DOT_1("Stator inter-turn short-circuit fault", 0.1),
    STATOR_ITSC_0_DOT_05("Stator inter-turn short-circuit fault", 0.05),
    FAULT_FREE("Fault-free", 0);

    private final String displayValue;

    private final double shortedCoils;

}
