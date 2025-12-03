package org.example.output;

import org.example.model.MetricsResult;

public class ConsoleMetricsPrinter implements MetricsPrinter {

    @Override
    public void print(MetricsResult result) {
        System.out.println();
        System.out.println("=== Metrics Report: " + result.jarFileName() + " ===");
        System.out.println();
        System.out.println("Total classes: " + result.totalClasses());
        System.out.println("Total methods: " + result.totalMethods());
        System.out.println("Total fields:  " + result.totalFields());
        System.out.println();
        System.out.println("Inheritance depth:");
        System.out.println("  Max: " + result.maxInheritanceDepth());
        System.out.printf("  Avg: %.2f%n", result.avgInheritanceDepth());
        System.out.println();
        System.out.println("ABC metrics:");
        System.out.println("  Assignments: " + result.totalAssignments());
        System.out.println("  Branches:    " + result.totalBranches());
        System.out.println("  Conditions:  " + result.totalConditions());
        System.out.printf("  ABC metric:  %.2f%n", result.abcMetric());
        System.out.println();
        System.out.printf("Avg overridden methods: %.2f%n", result.avgOverriddenMethods());
        System.out.printf("Avg fields per class:   %.2f%n", result.avgFieldsPerClass());
        System.out.println();
    }
}
