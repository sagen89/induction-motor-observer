package org.observer.services;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.observer.dto.scanning.CSVFile;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Scope(value = "singleton")
@ConfigurationProperties(prefix = "csv-writer-settings")
@RequiredArgsConstructor
public class CSVWriter {
    
    public final String FILE_FORMAT = ".csv";
    private final Logger logger = LogManager.getLogger(CSVWriter.class);

    private final Marker historyMarker = MarkerManager.getMarker("history");

    @Setter
    @Getter
    private CSVFile csvFile;

    private OutputStream output;


    public boolean interpolatedLineChartsToCSV(CSVFile csvFile, double[][] interpolatedLineCharts, Object[] header) {

        Path path = null;
        try {
            path = checkDirectoryAndName(csvFile);

            output = Files.newOutputStream(path);

            try (PrintWriter pw = new PrintWriter(output)) {
                pw.println(convertToCSV(header));

                Stream.of(interpolatedLineCharts)
                        .map(this::convertToCSV)
                        .forEach(pw::println);
            }

        } catch (IOException e) {
            logger.error("When saving interpolated line charts" +
                    " errors occurred: {}", e.toString());
            return false;
        }

        logger.info(historyMarker, "Interpolated line charts have been written to {}", csvFile.getFullPath());

        return Files.exists(path);
    }


    private Path checkDirectoryAndName(CSVFile csvFile) throws IOException {
        
        
        Path pathDirectory = Paths.get(csvFile.getDirectory());

        if (!Files.exists(pathDirectory)) {
            Files.createDirectories(pathDirectory);
            logger.info(historyMarker, "Directory {} has been created", pathDirectory.toString());
        }
        
        if (!csvFile.getName().endsWith(FILE_FORMAT)) {
            csvFile.setName(csvFile.getName().split("\\.")[0].concat(FILE_FORMAT));
        }

        Path path = Paths.get(csvFile.getFullPath());

        return path;
    }

    private String convertToCSV(Object[] data) {
        return Stream.of(data).map(String::valueOf)
                .map(this::escapeSpecialCharacters)
                .collect(Collectors.joining(","));
    }

    private String convertToCSV(double[] data) {
        return Arrays.stream(data)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));
    }

    private String escapeSpecialCharacters(String data) {
        if (data == null) {
            throw new IllegalArgumentException("Input data cannot be null");
        }
        String escapedData = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escapedData = "\"" + data + "\"";
        }
        return escapedData;
    }


}
