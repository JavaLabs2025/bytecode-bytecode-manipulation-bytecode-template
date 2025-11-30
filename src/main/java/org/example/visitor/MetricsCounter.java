package org.example.visitor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class MetricsCounter {
  private static final String OBJECT_CLASS_NAME = "java/lang/Object";

  public int maxDepth(Map<String, ArrayList<ClassInfo>> inheritanceGraph) {
    return leafs(inheritanceGraph, OBJECT_CLASS_NAME, 1)
      .stream()
      .max(Comparator.comparingInt(Leaf::depth))
      .orElse(new Leaf(OBJECT_CLASS_NAME, 1))
      .depth();
  }

  public double averageDepth(Map<String, ArrayList<ClassInfo>> inheritanceGraph) {
    return leafs(inheritanceGraph, OBJECT_CLASS_NAME, 1)
      .stream()
      .mapToInt(Leaf::depth)
      .average()
      .orElse(0.0);
  }

  public double overridenMethodsCount(Map<String, ArrayList<ClassInfo>> inheritanceGraph, Map<String, ClassInfo> classes) {
    var sum = 0L;
    var n = 0;
    for (var parent : inheritanceGraph.keySet()) {
      if (classes.get(parent) != null) {
        for (var child : inheritanceGraph.get(parent)) {
          var parentClassMethods = classes.get(parent).methods();
          var childClassMethods = child.methods();
          sum += childClassMethods.stream().filter(parentClassMethods::contains).count();
          n++;
        }
      }
    }
    return (double) sum / n;
  }

  private Set<Leaf> leafs(Map<String, ArrayList<ClassInfo>> inheritanceGraph, String clazz, int currentDepth) {
    var descendants = inheritanceGraph.get(clazz);
    if (descendants == null || descendants.isEmpty()) {
      return Set.of(new Leaf(clazz, currentDepth));
    }
    return descendants
      .stream()
      .flatMap(d -> leafs(inheritanceGraph, d.name(), currentDepth + 1).stream())
      .collect(Collectors.toSet());
  }
}
