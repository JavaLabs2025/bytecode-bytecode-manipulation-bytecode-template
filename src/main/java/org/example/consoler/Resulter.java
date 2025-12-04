package org.example.consoler;

public class Resulter {
    private final int maxDepth;
    private final double avgDepth;
    private final double avgABCMetric;
    private final double avgOverriddenMethods;
    private final double avgFieldsPerClass;

    public Resulter(int maxDepth, double avgDepth,
                    double avgABCMetric, double avgOverriddenMethods,
                    double avgFieldsPerClass) {
        this.maxDepth = maxDepth;
        this.avgDepth = avgDepth;
        this.avgABCMetric = avgABCMetric;
        this.avgOverriddenMethods = avgOverriddenMethods;
        this.avgFieldsPerClass = avgFieldsPerClass;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public double getAvgDepth() {
        return avgDepth;
    }

    public double getAvgABCMetric() {
        return avgABCMetric;
    }

    public double getAvgOverriddenMethods() {
        return avgOverriddenMethods;
    }

    public double getAvgFieldsPerClass() {
        return avgFieldsPerClass;
    }
}

