package org.example.coverage;

import java.util.*;

public class CoverageCollector {

    private static CoverageCollector instance;

    private final Map<String, Map<Integer, Integer>> lineCoverage = new HashMap<>();
    private final Set<String> executedMethods = new HashSet<>();
    private final Map<String, Map<Integer, String>> lineToMethodMapping = new HashMap<>();
    private final Map<String, Map<String, Set<Integer>>> methodLines = new HashMap<>();

    private CoverageCollector() {}

    public static CoverageCollector getInstance() {
        if (instance == null) {
            instance = new CoverageCollector();
        }
        return instance;
    }

    public static void methodEntered(String className, String methodName, String methodDesc) {
        getInstance().recordMethodExecution(className, methodName, methodDesc);
    }

    public static void lineExecuted(String className, String methodName,
                                    String methodDesc, int lineNumber) {
        getInstance().recordLineExecution(className, methodName, methodDesc, lineNumber);
    }

    private void recordMethodExecution(String className, String methodName, String methodDesc) {
        String methodKey = createMethodKey(className, methodName, methodDesc);
        executedMethods.add(methodKey);
    }

    private void recordLineExecution(String className, String methodName,
                                     String methodDesc, int lineNumber) {
        Map<Integer, Integer> classLines = lineCoverage.computeIfAbsent(
                className, k -> new HashMap<>());

        int currentCount = classLines.getOrDefault(lineNumber, 0);
        classLines.put(lineNumber, currentCount + 1);

        // Записываем, какой метод выполнил эту строку
        Map<Integer, String> mapping = lineToMethodMapping.computeIfAbsent(
                className, k -> new HashMap<>());
        mapping.put(lineNumber, methodName);
    }

    public void registerLineMapping(String className, Map<Integer, String> mapping) {
        lineToMethodMapping.put(className, new HashMap<>(mapping));
    }

    public void registerMethodLines(String className, String methodName,
                                    String methodDesc, Set<Integer> lines) {
        Map<String, Set<Integer>> classMethods = methodLines.computeIfAbsent(
                className, k -> new HashMap<>());

        String methodKey = methodName + methodDesc;
        classMethods.put(methodKey, new HashSet<>(lines));
    }

    public CoverageReport generateReport() {
        CoverageReport report = new CoverageReport();

        report.setTotalClasses(lineCoverage.size());
        report.setTotalMethods(executedMethods.size());
        report.setTotalCoveredLines(calculateTotalCoveredLines());
        report.setTotalExecutableLines(calculateTotalExecutableLines());

        return report;
    }

    private int calculateTotalCoveredLines() {
        return lineCoverage.values().stream()
                .mapToInt(Map::size)
                .sum();
    }

    private int calculateTotalExecutableLines() {
        return lineToMethodMapping.values().stream()
                .mapToInt(Map::size)
                .sum();
    }

    private String createMethodKey(String className, String methodName, String methodDesc) {
        return className + "#" + methodName + methodDesc;
    }
}