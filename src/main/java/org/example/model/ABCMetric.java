package org.example.model;

import lombok.Data;

@Data
public class ABCMetric {
    private long assignments;
    private long branches;
    private long conditions;
    private double metricValue;
}
