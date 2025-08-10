package org.observer.dto.measuring;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class FreqForMeasuring {

    @NotNull(message = "frequency cannot be null")
    @Positive(message = "frequency value cannot be negative")
    private Double frequency;

}
