package org.observer.dto.measuring;

import lombok.Data;

@Data
public class MeasuringResponse {

    private int fileExists;

    private Object[][] googleLineChartsData;

    private Object[][] googleTableChartData;


}
