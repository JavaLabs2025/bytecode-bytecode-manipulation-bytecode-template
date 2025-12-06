package org.example.metrics;

import java.util.ArrayList;
import java.util.List;

public class ClassMetrics {
    private String className;
    private int fields = 0;
    private final List<String> methods = new ArrayList<>();

    public List<String> getMethods() {
        return methods;
    }

    public void addMethodMetrics(String methodMetrics) {
        methods.add(methodMetrics);
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getClassName() {
        return className;
    }

    public int getFields() {
        return fields;
    }

    public void incrementFields() {
        fields++;
    }
}
