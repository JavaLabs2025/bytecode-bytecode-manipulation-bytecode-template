package org.example.model;

import lombok.Data;

@Data
public class MethodMetrics {
    private String signature;
    private ABCMetric abcMetric = new ABCMetric();

    public void setAssignments(long assignments) {
        this.getAbcMetric().setAssignments(assignments);
    }

    public void setBranches(long branches) {
        this.getAbcMetric().setBranches(branches);
    }

    public void setConditions(long conditions) {
        this.getAbcMetric().setConditions(conditions);
    }

    public void setMetricValue(double metricValue) {
        this.getAbcMetric().setMetricValue(metricValue);
    }
}
