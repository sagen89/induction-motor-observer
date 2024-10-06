package org.observer.config;

import lombok.Data;

import java.util.Objects;

@Data
public class SystemPort {

    private String name;

    private Integer baudRate;

    private Integer dataBits;

    private Integer  stopBits;

    private Integer  parity;

    private Integer readTimeout;

    private Integer writeTimeout;


    public boolean isReady() {
        return !((name == null) || (baudRate == null)
                || (dataBits == null) || (stopBits == null) || (parity == null));
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, baudRate, dataBits, stopBits, parity);
    }
}
