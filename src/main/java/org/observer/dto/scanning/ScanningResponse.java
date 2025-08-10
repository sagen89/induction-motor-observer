package org.observer.dto.scanning;

import lombok.Data;

@Data
public class ScanningResponse {

    private int fileExists;

    private Object[][] googleLineChartsData;
}
