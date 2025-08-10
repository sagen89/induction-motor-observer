package org.observer.dto.predict;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class BaseUrlForPredict {

//    @NotBlank(message = "base url cannot contain less than one character")
    private String baseUrl;

    @NotNull(message = "number  cannot be null")
    @Positive(message = "number cannot be negative")
    @Min(value = 1, message = "number value cannot be less than 1")
    @Digits(integer = 10, fraction = 0, message = "number value cannot be floating")
    private Integer numberOfEntityInTable;
}
