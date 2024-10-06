package org.observer.dto.scanning;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class ScanningResponse {

    private boolean scanning;

    private int fileExists;

    private Object[][] googleLineChartsData;

}
