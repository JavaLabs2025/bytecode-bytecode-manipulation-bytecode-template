package org.example.analyzer;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.example.model.ClassInfo;
import org.example.model.MethodInfo;
import org.example.model.MetricsResult;

public class MetricsCalculator {
    private static final String OBJECT_CLASS_NAME = "java/lang/Object";

    public MetricsResult calculate(Map<String, ClassInfo> classes, String jarFileName) {
        var regularClasses = classes.values().stream()
                .filter(c -> !c.isInterface())
                .toList();

        if (regularClasses.isEmpty()) {
            return MetricsResult.builder()
                    .jarFileName(jarFileName)
                    .build();
        }

        Map<String, Integer> depthCache = new HashMap<>();
        int maxDepth = 0;
        int totalDepth = 0;

        for (ClassInfo classInfo : regularClasses) {
            int depth = calculateDepth(classInfo.name(), classes, depthCache);
            maxDepth = Math.max(maxDepth, depth);
            totalDepth += depth;
        }
        double avgDepth = (double) totalDepth / regularClasses.size();

        long totalAssignments = 0;
        long totalBranches = 0;
        long totalConditions = 0;
        int totalMethods = 0;
        int totalFields = 0;

        for (ClassInfo classInfo : classes.values()) {
            for (MethodInfo method : classInfo.methods()) {
                totalAssignments += method.assignments();
                totalBranches += method.branches();
                totalConditions += method.conditions();
                totalMethods++;
            }
            totalFields += classInfo.fieldCount();
        }

        double abcMetric = Math.sqrt(
                (double) totalAssignments * totalAssignments +
                        (double) totalBranches * totalBranches +
                        (double) totalConditions * totalConditions
        );

        double avgFields = (double) totalFields / classes.size();

        Map<String, Set<String>> parentMethodsCache = new HashMap<>();
        int totalOverridden = 0;
        for (ClassInfo classInfo : regularClasses) {
            totalOverridden += countOverriddenMethods(classInfo, classes, parentMethodsCache);
        }
        double avgOverridden = (double) totalOverridden / regularClasses.size();

        return MetricsResult.builder()
                .jarFileName(jarFileName)
                .totalClasses(classes.size())
                .totalMethods(totalMethods)
                .totalFields(totalFields)
                .maxInheritanceDepth(maxDepth)
                .avgInheritanceDepth(avgDepth)
                .totalAssignments(totalAssignments)
                .totalBranches(totalBranches)
                .totalConditions(totalConditions)
                .abcMetric(abcMetric)
                .avgOverriddenMethods(avgOverridden)
                .avgFieldsPerClass(avgFields)
                .build();
    }

    private int calculateDepth(
            String className,
            Map<String, ClassInfo> classes,
            Map<String, Integer> cache
    ) {
        if (className == null || OBJECT_CLASS_NAME.equals(className)) {
            return 0;
        }

        if (cache.containsKey(className)) {
            return cache.get(className);
        }

        ClassInfo classInfo = classes.get(className);

        int depth;
        if (classInfo != null) {
            depth = 1 + calculateDepth(classInfo.superName(), classes, cache);
        } else {
            depth = 1;
        }

        cache.put(className, depth);
        return depth;
    }

    private int countOverriddenMethods(
            ClassInfo classInfo,
            Map<String, ClassInfo> classes,
            Map<String, Set<String>> cache
    ) {
        Set<String> parentMethods = new HashSet<>(
            collectSuperClassMethods(classInfo.superName(), classes, cache)
        );
        
        for (String iface : classInfo.interfaces()) {
            parentMethods.addAll(collectInterfaceMethods(iface, classes, cache));
        }

        int overridden = 0;
        for (MethodInfo method : classInfo.methods()) {
            if (!method.canBeOverride()) {
                continue;
            }

            String signature = method.name() + method.descriptor();
            if (parentMethods.contains(signature)) {
                overridden++;
            }
        }

        return overridden;
    }

    private Set<String> collectSuperClassMethods(
            String superName,
            Map<String, ClassInfo> classes,
            Map<String, Set<String>> cache
    ) {
        if (superName == null || OBJECT_CLASS_NAME.equals(superName)) {
            return Collections.emptySet();
        }

        if (cache.containsKey(superName)) {
            return cache.get(superName);
        }

        ClassInfo parent = classes.get(superName);
        if (parent == null) {
            return Collections.emptySet();
        }

        Set<String> methods = new HashSet<>(collectSuperClassMethods(parent.superName(), classes, cache));

        for (String iface : parent.interfaces()) {
            methods.addAll(collectInterfaceMethods(iface, classes, cache));
        }

        for (MethodInfo method : parent.methods()) {
            if (method.isOverrideable()) {
                methods.add(method.name() + method.descriptor());
            }
        }

        cache.put(superName, methods);
        return methods;
    }

    private Set<String> collectInterfaceMethods(
            String ifaceName,
            Map<String, ClassInfo> classes,
            Map<String, Set<String>> cache
    ) {
        if (ifaceName == null) {
            return Collections.emptySet();
        }

        if (cache.containsKey(ifaceName)) {
            return cache.get(ifaceName);
        }

        ClassInfo iface = classes.get(ifaceName);
        if (iface == null) {
            return Collections.emptySet();
        }

        Set<String> methods = new HashSet<>();

        for (String parentIface : iface.interfaces()) {
            methods.addAll(collectInterfaceMethods(parentIface, classes, cache));
        }

        for (MethodInfo method : iface.methods()) {
            if (!method.isConstructor() && !method.isStaticInitializer()) {
                methods.add(method.name() + method.descriptor());
            }
        }

        cache.put(ifaceName, methods);
        return methods;
    }
}

