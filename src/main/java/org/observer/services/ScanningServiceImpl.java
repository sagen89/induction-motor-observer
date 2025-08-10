package org.observer.services;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.dto.scanning.CSVFile;
import org.observer.dto.scanning.ScanTime;
import org.observer.dto.scanning.ScanningResponse;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScanningServiceImpl implements ScanningService{

    private final Logger logger = LogManager.getLogger(ScanningServiceImpl.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final RecipientOfCharts recipientOfCharts;

    private final CSVWriter writer;

    private int fileExists = 0;

    private ScanTime scanTime; // micro sec



    @Override
    public ScanningResponse getScanningResponse() {
        ScanningResponse response = new ScanningResponse();
        response.setGoogleLineChartsData(recipientOfCharts.getGoogleLineCharts(scanTime));

        response.setFileExists(fileExists);

        logger.info(historyMarker,"get: {}", response );

        return response;
    }
    @Override
    public boolean initializeScanningService(int id) {
        scanTime = new ScanTime();
        scanTime.setScanTime(0.);
        fileExists = 0;
        return recipientOfCharts.setObserversByMonitoringSystemEntity(id);
    }
    @Override
    public void executeScanning(ScanTime scanTime) {

        this.scanTime = scanTime;

        recipientOfCharts.getGoogleLineCharts(scanTime, true);

        fileExists = 0;
    }

    @Override
    public CSVFile getCSVFile() {
        return writer.getCsvFile();
    }

    @Override
    public void writeToCSVFile(CSVFile csvFile) {
        executeScanning(scanTime);

        fileExists = writer
                .interpolatedLineChartsToCSV(csvFile, recipientOfCharts.getInterpolatedLineChartsWithHeader()) ? 1 : -1;
    }


//    private void executeCommands(Commands commands, int transmittedValue) {
//        long commandNumber = communicator.getCommandNumber(commands.getModeNumber(),
//                observersSortedByArduinoPins.stream().map(ObserverEntity::getArduinoPins).collect(Collectors.toList()));
//
//        communicator.sendCommandToArduino(commandNumber, transmittedValue);
//
//        logger.info(historyMarker, "command {} and transmitted value {} has been sent to arduino"
//                , commandNumber, transmittedValue);
//
//    }
}
