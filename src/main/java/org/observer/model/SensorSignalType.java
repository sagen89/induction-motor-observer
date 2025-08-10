package org.observer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum SensorSignalType {

    BYTE("byte, int8_t, uint8_t", 1),
    INT("int, int16_t, uint16_t", 2),
    LONG("long, int32_t, unt32_t", 4),
    FLOAT("float", 4),
    DOUBLE("double", 8),
    INT64("int64_t, uint64_t", 8);

    private final String displayValue;

    private final int valueInBytes;

}
