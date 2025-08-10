package org.observer.services;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.dto.measuring.MeasuringResponse;
import org.observer.dto.scanning.CSVFile;
import org.observer.dto.scanning.ScanTime;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MeasuringServiceImpl implements MeasuringService{

    private final Logger logger = LogManager.getLogger(MeasuringServiceImpl.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    private final RecipientOfCharts recipientOfCharts;

    private final CSVWriter writer;

    private int fileExists = 0;

    private ScanTime scanTime;

    private double frequency;

    @Override
    public MeasuringResponse getMeasuringResponse() {

        MeasuringResponse response = new MeasuringResponse();
        Object[][] googleLineCharts = recipientOfCharts.getGoogleLineCharts(scanTime);
        response.setGoogleLineChartsData(googleLineCharts);

        Object[][] googleTableCharts = googleLineCharts.length > 1 ?
                recipientOfCharts.getGoogleTableCharts(frequency) : new Object[1][];
        response.setGoogleTableChartData(googleTableCharts);

        response.setFileExists(fileExists);
        logger.info(historyMarker,"get: {}", response );

        return response;
    }

    @Override
    public boolean initializeMeasuringService(int id) {
        scanTime = new ScanTime();
        scanTime.setScanTime(0.);
        fileExists = 0;
        return recipientOfCharts.setObserversByMonitoringSystemEntity(id);
    }

    @Override
    public void executeMeasuring(double frequency, ScanTime scanTime) {

        this.scanTime = scanTime;
        this.frequency = frequency;
        recipientOfCharts.getGoogleLineCharts(scanTime, true);

        fileExists = 0;

    }

    @Override
    public CSVFile getCSVFile() {
        return writer.getCsvFile();
    }

    @Override
    public void writeToCSVFile(CSVFile csvFile) {
        executeMeasuring(frequency, scanTime);

        fileExists = writer
                .interpolatedLineChartsToCSV(csvFile, recipientOfCharts.getInterpolatedLineChartsWithHeader()) ? 1 : -1;
    }
}
