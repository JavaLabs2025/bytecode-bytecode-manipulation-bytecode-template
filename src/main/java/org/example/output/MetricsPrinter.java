package org.example.output;

import org.example.model.MetricsResult;

public interface MetricsPrinter {
    void print(MetricsResult result);
}
