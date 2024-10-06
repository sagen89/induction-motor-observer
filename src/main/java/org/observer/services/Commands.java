package org.observer.services;

import lombok.Getter;
public enum Commands {

    BLINK("blink", (byte) 101),
    INITIALIZE_SENSOR("init", Byte.MAX_VALUE),
    SCANNING_ONE_SENSOR("one", (byte) 1),
    SCANNING_TWO_SENSOR("two", (byte) 2),
    SCANNING_THREE_SENSOR("two", (byte) 3);

    @Getter
    private String mode;
    @Getter
    private Byte modeNumber;

    Commands(String mode, Byte modeNumber) {
        this.mode = mode;
        this.modeNumber = modeNumber;
    }

}
