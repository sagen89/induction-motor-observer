package org.observer.dto.scanning;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ScanTime {

    @NotNull(message = "scan time cannot be null")
    @Positive(message = "scan time value cannot be negative")
    private Double scanTime;

}
