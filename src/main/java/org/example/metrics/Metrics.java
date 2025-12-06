package org.example.metrics;

import java.util.*;

public class Metrics {
    private final Map<String, Integer> overriddenMethodsCounter = new HashMap<>();
    private final Map<String, List<String>> classMethods = new HashMap<>();
    private final Map<String, Integer> classFields = new HashMap<>();
    private final Map<String, String> classToSuperClass = new HashMap<>();
    private final Map<String, Integer> extendsDepths = new HashMap<>();
    private final List<ABCMetrics> abcMetricsList = new ArrayList<>();

    public void putClassToSuperClass(String className, String superClassName) {
        classToSuperClass.put(className, superClassName);
    }

    public void addABCMetrics(ABCMetrics abcMetrics) {
        abcMetricsList.add(abcMetrics);
    }

    public void putClassFields(String className, int fields) {
        this.classFields.put(className, fields);
    }

    public void putClassMethods(String className, List<String> methodSignatures) {
        this.classMethods.put(className, methodSignatures);
    }

    public void calculateClassesDepth() {
        for (String className : classToSuperClass.keySet()) {
            calculateDepth(className);
            countOverriddenMethods(className);
        }
    }

    private int calculateDepth(String className) {
        if (extendsDepths.containsKey(className)) {
            return extendsDepths.get(className);
        }

        String superClassName = classToSuperClass.get(className);

        int depth;
        if (superClassName == null) {
            depth = 1;
        } else {
            int superDepth = calculateDepth(superClassName);
            depth = superDepth + 1;
        }

        extendsDepths.put(className, depth);
        return depth;
    }

    private void countOverriddenMethods(String className) {
        List<String> methods = classMethods.get(className);
        if (!classToSuperClass.containsKey(className)) {
            overriddenMethodsCounter.put(className, 0);
            return;
        }

        String parentClassName = classToSuperClass.get(className);
        Set<String> allParentMethods = new HashSet<>();

        while (parentClassName != null && classToSuperClass.containsKey(parentClassName)) {
            if (classMethods.containsKey(parentClassName)) {
                allParentMethods.addAll(classMethods.get(parentClassName));
            }

            parentClassName = classToSuperClass.get(parentClassName);
        }

        int counter = 0;

        for (String method : methods) {
            if (allParentMethods.contains(method)) {
                counter++;
            }
        }

        overriddenMethodsCounter.put(className, counter);
    }

    public int getMaxDepth() {
        return extendsDepths.values().stream().max(Integer::compareTo).orElse(0);
    }

    public double getAverageDepth() {
        return extendsDepths.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    public double getAverageAbc() {
        return abcMetricsList.stream()
                .map((ABCMetrics::getAbc))
                .mapToDouble(Double::intValue)
                .average()
                .orElse(0.0);

    }

    public double getAverageFieldsCount() {
        return classFields.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    public double getAverageOverriddenMethods() {
        return overriddenMethodsCounter.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }
}
