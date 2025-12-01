package org.example.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ClassMetrics {
    private String name;
    private String parentClassName;
    private int fieldCount;
    private List<MethodMetrics> methodMetrics = new ArrayList<>();

    public void addMetrics(MethodMetrics methodMetrics) {
        this.methodMetrics.add(methodMetrics);
    }
}
