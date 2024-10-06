package org.observer.services;

import org.observer.config.SystemPort;
import org.observer.dto.ReceptionResponse;

public interface ReceptionService {

    ReceptionResponse getResponse();

    void openSerialPort(SystemPort systemPort);

    void closeSerialPort();

    void blink();

    SystemPort getSystemPort();

    int getIdByNumberOfEntityInTable(int number);

}
