package org.observer.dto.detection;

import lombok.Data;

import java.util.Arrays;

@Data
public class NormData {

    private String[] kind;

    private double[][] time;

    private double[][] value;

    @Override
    public String toString() {
        return "\nNormData{" +
                "kind=" + Arrays.toString(kind) + "\n" +
                ", time=" + Arrays.deepToString(time)+ "\n" +
                ", value=" + Arrays.deepToString(value) + "\n" +
                "}\n";
    }
}
