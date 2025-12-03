package org.example.output;

import java.io.IOException;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.model.MetricsResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JsonMetricsPrinter implements MetricsPrinter {

    private static final Logger LOGGER = LoggerFactory.getLogger(JsonMetricsPrinter.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final Path outputPath;

    public JsonMetricsPrinter(Path outputPath) {
        this.outputPath = outputPath;
    }

    @Override
    public void print(MetricsResult result) {
        try {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(outputPath.toFile(), result);
        } catch (IOException e) {
            LOGGER.error("Failed to write json metrics: {}", e.getMessage(), e);
        }
    }
}
