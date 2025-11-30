package org.example.visitor;

import java.util.HashSet;
import java.util.List;

public record ClassInfo (
  String name,
  Boolean isInterface,
  String superName,
  HashSet<String> interfaces,
  List<MethodSignature> methods,
  List<String> fields,
  MethodMetrics methodMetrics
) {}
