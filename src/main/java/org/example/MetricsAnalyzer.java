package org.example;

import org.example.consoler.Config;
import org.example.consoler.Resulter;
import org.example.misc.ClassHierarchyBuilder;
import org.example.misc.ConfigReader;
import org.example.misc.JsonMarshaler;
import org.example.visitorы.*;

import java.io.IOException;
import java.util.List;

public class MetricsAnalyzer {

    public static void main(String[] args) {
        try {
            Config config = ConfigReader.readConfig();
            String inputJar = config.getInputJar();
            String outputJson = config.getOutputJson();
            Resulter metrics = analyzeJar(inputJar);
            print(metrics);
            JsonMarshaler.write(metrics, outputJson);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Resulter analyzeJar(String jarPath) throws IOException {
        JarAnalyzer jarAnalyzer = new JarAnalyzer(jarPath);
        
        ClassHierarchyBuilder hierarchyBuilder = new ClassHierarchyBuilder();
        jarAnalyzer.processClasses(hierarchyBuilder);
        
        List<ClassMetrics> classMetricsList;

        MultiVisitor multiVisitor = getMultiVisitor(hierarchyBuilder);

        jarAnalyzer.processClasses(multiVisitor);
        classMetricsList = multiVisitor.getClassMetricsList();
        
        return calculateAggregatedMetrics(classMetricsList);
    }

    private static MultiVisitor getMultiVisitor(ClassHierarchyBuilder hierarchyBuilder) {
        DepthVisitor inheritanceVisitor = new DepthVisitor(hierarchyBuilder);
        ABCMetricVisitor abcVisitor = new ABCMetricVisitor();
        OverriddenMethodsVisitor overriddenVisitor = new OverriddenMethodsVisitor(hierarchyBuilder);
        FieldsCounterVisitor fieldsVisitor = new FieldsCounterVisitor();

        return new MultiVisitor(
            inheritanceVisitor, abcVisitor, overriddenVisitor, fieldsVisitor
        );
    }

    private static Resulter calculateAggregatedMetrics(
            List<ClassMetrics> classMetricsList) {
        
        if (classMetricsList.isEmpty()) {
            return new Resulter(0, 0.0, 0.0, 0.0, 0.0);
        }

        int maxInheritanceDepth = 0;
        double totalInheritanceDepth = 0;
        double totalABCMetric = 0;
        double totalOverriddenMethods = 0;
        double totalFields = 0;
        int classCount = 0;

        for (ClassMetrics cm : classMetricsList) {
            if (cm.getDepth() > maxInheritanceDepth) {
                maxInheritanceDepth = cm.getDepth();
            }
            totalInheritanceDepth += cm.getDepth();
            totalABCMetric += cm.getAbcMetric();
            totalOverriddenMethods += cm.getOverriddenMethodsCount();
            totalFields += cm.getFieldsCount();
            classCount++;
        }

        double avgInheritanceDepth = totalInheritanceDepth / classCount;
        double avgABCMetric = totalABCMetric / classCount;
        double avgOverriddenMethods = totalOverriddenMethods / classCount;
        double avgFieldsPerClass = totalFields / classCount;

        return new Resulter(
            maxInheritanceDepth,
            avgInheritanceDepth,
            avgABCMetric,
            avgOverriddenMethods,
            avgFieldsPerClass
        );
    }

    private static void print(Resulter metrics) {
        System.out.println("====Metrics====\n");
        System.out.println("Maximum Depth: " + metrics.getMaxDepth());
        System.out.println("Average Depth: " + String.format("%.2f", metrics.getAvgDepth()));
        System.out.println("Average ABC Metric: " + String.format("%.2f", metrics.getAvgABCMetric()));
        System.out.println("Average Overridden Methods: " + String.format("%.2f", metrics.getAvgOverriddenMethods()));
        System.out.println("Average Fields per Class: " + String.format("%.2f", metrics.getAvgFieldsPerClass()));
    }
}

