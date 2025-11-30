package org.example.visitor;

public record MethodMetrics(
  int assignments,
  int branches,
  int conditionals
) {

  public MethodMetrics merge(MethodMetrics other) {
    return new MethodMetrics(
      assignments + other.assignments,
      branches + other.branches,
      conditionals + other.conditionals
    );
  }

  public double abc() {
    return Math.sqrt(assignments * assignments + branches * branches + conditionals * conditionals);
  }
}
