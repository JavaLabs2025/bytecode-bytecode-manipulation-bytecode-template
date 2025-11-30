package org.example;

import org.example.visitor.*;
import org.objectweb.asm.ClassReader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class JarAnalyzer {

  public static void main(String[] args) throws IOException {
    PrettyPrinter printer = new PrettyPrinter();
    MetricsCounter metricsCounter = new MetricsCounter();
    Map<String, ArrayList<ClassInfo>> graph = new HashMap<>();
    Map<String, ClassInfo> classesByNames = new HashMap<>();
    var abcMetrics = new MethodMetrics(0, 0, 0);
    var nClasses = 0;
    var classFields = 0L;

    try (JarFile sampleJar = new JarFile("src/main/resources/sample.jar")) {
      Enumeration<JarEntry> enumeration = sampleJar.entries();

      while (enumeration.hasMoreElements()) {
        JarEntry entry = enumeration.nextElement();
        if (entry.getName().endsWith(".class")) {
          var classInfo = getClassInfo(sampleJar, entry, classesByNames, graph);
          abcMetrics = abcMetrics.merge(classInfo.methodMetrics());
          if (!classInfo.isInterface()) {
            nClasses++;
            classFields += classInfo.fields().size();
          }
        }
      }

      var outputMetrics = new OutputMetrics(
        metricsCounter.maxDepth(graph),
        metricsCounter.averageDepth(graph),
        (double) classFields / nClasses,
        metricsCounter.overridenMethodsCount(graph, classesByNames),
        abcMetrics,
        abcMetrics.abc()
      );

      var reportFile = new File("metrics/metrics.json");
      printer.print(outputMetrics, System.out, new FileOutputStream(reportFile));
    }
  }

  private static ClassInfo getClassInfo(
    JarFile sampleJar,
    JarEntry entry,
    Map<String, ClassInfo> classesByNames,
    Map<String, ArrayList<ClassInfo>> graph
  ) throws IOException {
    ClassAnalyzer cp = new ClassAnalyzer();
    ClassReader cr = new ClassReader(sampleJar.getInputStream(entry));
    cr.accept(cp, 0);
    var classInfo = cp.toClassInfo();
    classesByNames.put(classInfo.name(), classInfo);
    addInheritanceEdges(graph, classInfo);
    return classInfo;
  }

  private static void addInheritanceEdges(Map<String, ArrayList<ClassInfo>> graph, ClassInfo classInfo) {
    graph.computeIfAbsent(
      classInfo.superName(),
      k -> new ArrayList<>()).add(classInfo);
    classInfo.interfaces().forEach(i -> {
      graph.computeIfAbsent(i, k -> new ArrayList<>()).add(classInfo);
    });
  }
}
