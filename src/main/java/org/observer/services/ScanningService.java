package org.observer.services;

import org.observer.dto.scanning.CSVFile;
import org.observer.dto.scanning.ScanTime;
import org.observer.dto.scanning.ScanningResponse;

public interface ScanningService {

    ScanningResponse getScanningResponse();

    boolean initializeScanningService(int id);

    void executeScanning(ScanTime scanTime);

    CSVFile getCSVFile();

    void writeToCSVFile(CSVFile csvFile);

}
