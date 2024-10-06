package org.observer.dto.scanning;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.Objects;

@Data
public class CSVFile {

    @NotBlank(message = "directory cannot contain less than one character")
    private String directory;

    @NotBlank(message = "name cannot contain less than one character")
    private String name;

    public String getFullPath() {
        return directory.concat(name);
    }

}
