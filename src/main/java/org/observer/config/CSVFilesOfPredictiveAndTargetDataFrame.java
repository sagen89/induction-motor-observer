package org.observer.config;

import lombok.Data;

@Data
public class CSVFilesOfPredictiveAndTargetDataFrame {

    private final String[] headersOfPredictiveDataFrame = {"id", "kind", "time", "value"};

    private final String[] headersOfTargetDataFrame = {"id", "kz", "f", "nag", "ua", "ia", "n", "pred"};

    private String directory;

    private String fileNameOfPredictorDataFrame;

    private String fileNameOfTargetDataframe;


    public String getFullPathOfPredictorDataFrame() {
        return (directory.concat("/")).concat(fileNameOfPredictorDataFrame);
    }

    public String getFullPathOfTargetDataFrame() {
        return (directory.concat("/")).concat(fileNameOfTargetDataframe);
    }

}
