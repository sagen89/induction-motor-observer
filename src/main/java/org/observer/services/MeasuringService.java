package org.observer.services;

import org.observer.dto.measuring.FreqForMeasuring;
import org.observer.dto.measuring.MeasuringResponse;
import org.observer.dto.scanning.CSVFile;
import org.observer.dto.scanning.ScanTime;


public interface MeasuringService {

    MeasuringResponse getMeasuringResponse();

    boolean initializeMeasuringService(int id);

    void executeMeasuring(double frequency, ScanTime scanTime);

    CSVFile getCSVFile();

    void writeToCSVFile(CSVFile csvFile);

}
