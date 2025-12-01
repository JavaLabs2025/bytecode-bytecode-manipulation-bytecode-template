package org.example.model;

import lombok.Data;

@Data
public class AnalyzeResult {
    private int maxInheritanceDepth;
    private double averageExtendsLength;
    private double averageOverridesMethods;
    private double averageFieldsInClass;
    private double averageAbcMetric;
}
