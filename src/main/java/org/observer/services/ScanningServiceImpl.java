package org.observer.services;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.exception.NonMonotonicSequenceException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.hibernate.Session;
import org.observer.dto.scanning.CSVFile;
import org.observer.dto.scanning.ScanningResponse;
import org.observer.model.MonitoringSystemEntity;
import org.observer.model.ObserverEntity;
import org.observer.model.RecordEntity;
import org.observer.repositories.MonitoringSystemDAO;
import org.springframework.stereotype.Service;


import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScanningServiceImpl implements ScanningService{

    private final Logger logger = LogManager.getLogger(ScanningServiceImpl.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final MonitoringSystemDAO monitoringSystemDAO;

    private final Communicator communicator;

    private final RecordsHandler recordsHandler;

    private final CSVWriter writer;

    @Getter
    private MonitoringSystemEntity monitoringSystemEntity;

    @Getter
    private boolean initialized;

    private boolean scanning;

    private int fileExists = 0;

    private List<ObserverEntity> observersSortedByArduinoPins;



    @Override
    public ScanningResponse getScanningResponse() {
        ScanningResponse response = new ScanningResponse();
        response.setScanning(scanning);

        if (scanning) {
            response.setGoogleLineChartsData(recordsHandler.getGoogleLineCharts());
        } else {
            response.setGoogleLineChartsData(new Object[1][1]);
        }

        response.setFileExists(fileExists);

        logger.info(historyMarker,"get: {}", response );

        return response;
    }
    @Override
    public void initializeMonitoringSystemEntity(int id) {

        Session session = monitoringSystemDAO.getSession();

        monitoringSystemEntity =  monitoringSystemDAO.findById(session, id);

        if (monitoringSystemEntity == null) {
            initialized = false;

            logger.info(historyMarker, " monitoring system entity with the number={} was not found", id);
        } else {
            initialized = true;
//            observersSortedByArduinoPins = monitoringSystemEntity.getObserverEntitySet().stream().sorted((o1, o2) -> Long.compare((communicator.getCommandNumber((byte) 1, List.of(o2.getArduinoPins()))),
//                    (communicator.getCommandNumber((byte) 1, List.of(o1.getArduinoPins()))))).collect(Collectors.toList());

            observersSortedByArduinoPins = monitoringSystemEntity.getObserverEntitySet().stream().sorted(this::compareObserverEntities).collect(Collectors.toList());

            logger.info(historyMarker, "initialize entity: {}", monitoringSystemEntity);

            observersSortedByArduinoPins.
                    forEach(o -> logger.info(historyMarker, "initialize entity: {} with sensor: {}",
                            o, o.getId().getSensorEntity()));



            session.close();
        }

        scanning = false;
    }
    @Override
    public void startScanning(double scanTime) {

        int amountOfRecordsPerSensor =communicator
                .determineAndSendCommandToArduino(observersSortedByArduinoPins, scanTime);

        RecordEntity[][] recordEntities = communicator
                .getRecords(observersSortedByArduinoPins, amountOfRecordsPerSensor);

        try {
            recordsHandler.setDataForConversion(recordEntities, observersSortedByArduinoPins);
            recordsHandler.performConversion();
            scanning = true;
        } catch (NonMonotonicSequenceException ex) {
            scanning = false;
        }

        fileExists = 0;
    }

    @Override
    public CSVFile getCSVFile() {
        return writer.getCsvFile();
    }

    @Override
    public void writeToCSVFile(CSVFile csvFile) {
        Object[] header = recordsHandler.fillHeaderOfInterpolatedLineCharts();

        fileExists = writer
                .interpolatedLineChartsToCSV(csvFile, recordsHandler.getInterpolatedLineCharts(), header) ? 1 : -1;
    }

    private int compareObserverEntities(ObserverEntity o1, ObserverEntity o2) {
        long l1 = communicator.getCommandNumber((byte) 1, List.of(o1.getArduinoPins()));
        long l2 = communicator.getCommandNumber((byte) 1, List.of(o2.getArduinoPins()));
        return Long.compare(l2, l1);
    }

    private void executeCommands(Commands commands, int transmittedValue) {
        long commandNumber = communicator.getCommandNumber(commands.getModeNumber(),
                observersSortedByArduinoPins.stream().map(ObserverEntity::getArduinoPins).collect(Collectors.toList()));

        communicator.sendCommandToArduino(commandNumber, transmittedValue);

        logger.info(historyMarker, "command {} and transmitted value {} has been sent to arduino"
                , commandNumber, transmittedValue);

    }
}
