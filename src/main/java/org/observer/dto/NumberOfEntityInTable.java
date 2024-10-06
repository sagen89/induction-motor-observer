package org.observer.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class NumberOfEntityInTable {

    @NotNull(message = "number  cannot be null")
    @Positive(message = "number cannot be negative")
    @Min(value = 1, message = "number value cannot be less than 1")
    @Digits(integer = 10, fraction = 0, message = "number value cannot be floating")
    private Integer number;
    
}
