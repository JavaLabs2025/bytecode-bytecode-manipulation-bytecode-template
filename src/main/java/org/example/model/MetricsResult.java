package org.example.model;

import lombok.Builder;

@Builder
public record MetricsResult(
        String jarFileName,
        int totalClasses,
        int totalMethods,
        int totalFields,
        int maxInheritanceDepth,
        double avgInheritanceDepth,
        long totalAssignments,
        long totalBranches,
        long totalConditions,
        double abcMetric,
        double avgOverriddenMethods,
        double avgFieldsPerClass
) {}
