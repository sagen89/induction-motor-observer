package org.observer.services;

import org.observer.dto.scanning.CSVFile;
import org.observer.dto.scanning.ScanningResponse;
import org.observer.model.MonitoringSystemEntity;

public interface ScanningService {

    ScanningResponse getScanningResponse();

    void initializeMonitoringSystemEntity(int id);

    MonitoringSystemEntity getMonitoringSystemEntity();

    boolean isInitialized();

    void startScanning(double scanTime);

    CSVFile getCSVFile();

    void writeToCSVFile(CSVFile csvFile);

}
