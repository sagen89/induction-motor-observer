package org.observer.dto.predict;

import lombok.Data;
import org.observer.dto.scanning.ScanningResponse;
import org.observer.model.FaultType;
import org.observer.model.LevelOfLoadType;

@Data
public class PredictResponse extends ScanningResponse {

    private double probabilityOfMotorFault;

    private int stacked;

    private final FaultType[] faultTypesValues;
    private final LevelOfLoadType[] loadTypesValues;


    public PredictResponse() {
        this.faultTypesValues = FaultType.values();
        this.loadTypesValues = LevelOfLoadType.values();
    }
}
