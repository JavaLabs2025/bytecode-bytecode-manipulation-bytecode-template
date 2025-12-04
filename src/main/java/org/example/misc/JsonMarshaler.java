package org.example.misc;

import org.example.consoler.Resulter;

import java.io.FileWriter;
import java.io.IOException;

public class JsonMarshaler {
    public static void write(Resulter metrics, String outputPath) throws IOException {
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write("{\n");
            writer.write("  \"Max Depth\": " + metrics.getMaxDepth() + ",\n");
            writer.write("  \"Average Depth\": " + String.format("%.2f", metrics.getAvgDepth()) + ",\n");
            writer.write("  \"Average ABC Metric\": " + String.format("%.2f", metrics.getAvgABCMetric()) + ",\n");
            writer.write("  \"Average Overridden Methods\": " + String.format("%.2f", metrics.getAvgOverriddenMethods()) + ",\n");
            writer.write("  \"Average Fields per Class\": " + String.format("%.2f", metrics.getAvgFieldsPerClass()) + "\n");
            writer.write("}\n");
        }
    }
}

