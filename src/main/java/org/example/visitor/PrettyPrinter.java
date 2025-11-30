package org.example.visitor;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.util.Arrays;

public class PrettyPrinter {
  private final ObjectMapper objectMapper = new ObjectMapper();

  public void print(OutputMetrics metrics, OutputStream... outputs) {
    Arrays.stream(outputs).forEach((out) -> print(metrics, out));
  }

  public void print(OutputMetrics metrics, OutputStream stream) {
    try (
      OutputStreamWriter ow = new OutputStreamWriter(stream);
      BufferedWriter bw = new BufferedWriter(ow)
    ) {
      var jsonMetrics = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(metrics);
      bw.write(jsonMetrics);
      bw.flush();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
