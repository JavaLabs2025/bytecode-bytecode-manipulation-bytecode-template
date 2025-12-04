package org.example;

public class ClassMetrics {
    private final String className;
    private int depth;
    private double abcMetric;
    private int overriddenMethodsCount;
    private int fieldsCount;

    public ClassMetrics(String className) {
        this.className = className;
        this.depth = 0;
        this.abcMetric = 0.0;
        this.overriddenMethodsCount = 0;
        this.fieldsCount = 0;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public double getAbcMetric() {
        return abcMetric;
    }

    public void setAbcMetric(double abcMetric) {
        this.abcMetric = abcMetric;
    }

    public int getOverriddenMethodsCount() {
        return overriddenMethodsCount;
    }

    public void setOverriddenMethodsCount(int overriddenMethodsCount) {
        this.overriddenMethodsCount = overriddenMethodsCount;
    }

    public int getFieldsCount() {
        return fieldsCount;
    }

    public void setFieldsCount(int fieldsCount) {
        this.fieldsCount = fieldsCount;
    }
}

