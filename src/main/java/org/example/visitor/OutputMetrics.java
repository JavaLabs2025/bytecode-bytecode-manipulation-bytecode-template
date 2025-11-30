package org.example.visitor;

public record OutputMetrics(
  int maxDepth,
  double averageDepth,
  double averageClassFieldsCount,
  double averageOverridenMethodsCount,
  MethodMetrics abcMetrics,
  double abc
) {}
