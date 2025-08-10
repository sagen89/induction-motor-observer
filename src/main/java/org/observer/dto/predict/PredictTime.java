package org.observer.dto.predict;

import lombok.Data;
import org.observer.dto.scanning.ScanTime;

import java.util.Date;

@Data
public class PredictTime extends ScanTime {

    private Date id;

    public PredictTime() {
        this.id = new Date();
    }
}
