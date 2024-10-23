package org.observer.services;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortInvalidPortException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.hibernate.Session;
import org.observer.config.SystemPort;
import org.observer.dto.ReceptionResponse;
import org.observer.model.*;
import org.observer.repositories.MonitoringSystemDAO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReceptionServiceImpl implements ReceptionService {

    private final Logger logger = LogManager.getLogger(ReceptionServiceImpl.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final Communicator communicator;

    private final MonitoringSystemDAO monitoringSystemDAO;

    private final int amountOfColumnOfTable = 4;

    @Getter
    private SystemPort systemPort;

    private boolean serialPortIsInvalid;

    private List<MonitoringSystemEntity> monitoringSystemEntityList;


    @Override
    public ReceptionResponse getResponse() {

        ReceptionResponse response = new ReceptionResponse();
        response.setPortIsOpen(communicator.getPortIsOpen());
        response.setSerialPortIsInvalid(serialPortIsInvalid);
        response.setNamesPort(getSystemPortNames(SerialPort.getCommPorts()));
        response.setTableOfDiagnosableElectricalMachinesTable(fillTableOfDiagnosableElectricalMachines());
        initSystemPort();

        logger.info(historyMarker,"get: {}, {}", response, systemPort );
        return response;
    }

    @Override
    public void openSerialPort(SystemPort systemPort) {
        try {
            communicator.getAccessToPort(systemPort);
            serialPortIsInvalid = false;
        } catch (SerialPortInvalidPortException | NullPointerException ex) {
            serialPortIsInvalid = true;
            logger.error("when opening port error occurred: {}", ex.toString());
        }
    }

    @Override
    public void closeSerialPort() {
        communicator.stopCommunicating();
    }

    @Override
    public void blink() {
        long commandNumber = communicator.getCommandNumber(Commands.BLINK.getModeNumber(), List.of());
        communicator.sendCommandToArduino(commandNumber, 0);
    }

    private void initSystemPort() {
        if (communicator.getPortIsOpen() <= 0) {
            systemPort = new SystemPort();
        } else {
            try {
                systemPort.setName(communicator.getSystemPortName());
                systemPort.setBaudRate(communicator.getBaudRate());
                systemPort.setDataBits(communicator.getDataBits());
                systemPort.setStopBits(communicator.getStopBits());
                systemPort.setParity(communicator.getParity());
            } catch (NullPointerException ex) {
                systemPort = new SystemPort();
            }
        }
    }

    private List<String> getSystemPortNames(SerialPort[] commPorts) {
        if (communicator.getPortIsOpen() <=0) {
            return Arrays.stream(commPorts)
                    .map(com.fazecast.jSerialComm.SerialPort::getSystemPortName)
                    .toList();
        } else {
            return new ArrayList<>(){{add(communicator.getSystemPortName());}};
        }
    }

    private Object[][] fillTableOfDiagnosableElectricalMachines() {
        Session session = monitoringSystemDAO.getSession();
        monitoringSystemEntityList = monitoringSystemDAO
                .getMonitoringSystemEntities(session);

        int amountOfRows = monitoringSystemEntityList.isEmpty()? 1: (monitoringSystemEntityList.size() + 1);

        Object[][] table = new Object[amountOfRows][amountOfColumnOfTable];

        for (int j = 0; j < amountOfColumnOfTable; j++) {
            table[0][0] = "machines serial number";
            table[0][1] = "sensors";
            table[0][2] = "fault";
            table[0][3] = "measuring variable";

        }


        for (int i = 1; i < amountOfRows; i++) {
            MonitoringSystemEntity entity = monitoringSystemEntityList.get(i - 1);

            table[i][0] = entity.getObserverEntitySet().stream().findFirst().get()
                    .getId().getMachineEntity().getSerialNumber();

            table[i][1] = entity.getObserverEntitySet().stream()
                    .map(ObserverEntity::getId).map(ObserverKey::getSensorEntity)
                    .map(SensorEntity::getName).collect(Collectors.joining(", "));

            table[i][2] = entity.getFaultType().getDisplayValue();
            table[i][3] = entity.getObserverEntitySet().stream()
                    .map(ObserverEntity::getMeasuringVariableType
                    ).map(MeasuringVariableType::getDisplayValue)
                    .collect(Collectors.joining(", "));
        }
        session.close();
        return table;
    }

    public int getIdByNumberOfEntityInTable(int number) {
        int index = number-1;
        if (index < 0 || number > monitoringSystemEntityList.size()) {
            return -1;
        } else {
            return monitoringSystemEntityList.get(number-1).getId();
        }
    }


}
