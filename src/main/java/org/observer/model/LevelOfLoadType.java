package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum LevelOfLoadType {

    FULL("Full load", 1.25),
    RATED("Rated load", 1.),
    HALF("half load", 0.5),
    NO_LOAD("No-load", 0.);

    private final String displayValue;

    private final Double level;

}
