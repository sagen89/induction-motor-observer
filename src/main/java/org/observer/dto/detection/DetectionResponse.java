package org.observer.dto.detection;

import lombok.Data;
import org.observer.dto.scanning.ScanningResponse;

@Data
public class DetectionResponse extends ScanningResponse {

    private Object[][] googleLineChartsNormData;

    private Object[][] googleDonutCharts;

    private String answer;

    private String frequency;


}
