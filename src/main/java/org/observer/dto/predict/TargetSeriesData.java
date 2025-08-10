package org.observer.dto.predict;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.observer.model.FaultType;
import org.observer.model.LevelOfLoadType;

import java.util.Date;

@Data
public class TargetSeriesData {

    private Date id;

    @NotNull
    private FaultType faultType;

//    @NotNull(message = "frequency's value cannot be null")
//    @Positive(message = "frequency's value cannot be negative")
    private Double frequency;

//    @NotNull
    private LevelOfLoadType loadType;

    private Double ua;

    private Double ia;

    private Double n;

    private Double pred;


    public Object[][] to2dArray(){
        return new Object[][] {{id, faultType.getShortedCoils(), frequency, loadType.getLevel(), ua, ia, n, pred}};
    }

}
