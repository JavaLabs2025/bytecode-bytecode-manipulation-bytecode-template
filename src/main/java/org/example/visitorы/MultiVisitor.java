package org.example.visitorы;

import org.example.ClassMetrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Композитный {@link ClassVisitor}, который собирает все метрики за один проход:
 * глубину наследования, ABC-метрику, переопределенные методы и количество полей.
 */
public class MultiVisitor extends ClassVisitor {
    private final Map<String, String> classToParent = new HashMap<>();
    private final Map<String, Integer> depthCache = new HashMap<>();
    
    private final Map<String, ClassMetrics> metricsMap = new HashMap<>();
    private String currentClassName;
    private final Map<String, List<Double>> classABCMetrics = new HashMap<>();
    private final Map<String, Set<String>> classMethods = new HashMap<>();
    private Set<String> currentMethods;
    private int currentFieldCount;

    public MultiVisitor() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, 
                     String superName, String[] interfaces) {
        // Игнорируем интерфейсы
        if ((access & Opcodes.ACC_INTERFACE) != 0) {
            return;
        }
        
        currentClassName = name;
        
        // Строим иерархию классов
        if (superName != null) {
            classToParent.put(name, superName);
        }
        
        metricsMap.computeIfAbsent(name, ClassMetrics::new);
        classABCMetrics.put(name, new ArrayList<>());
        currentMethods = new HashSet<>();
        currentFieldCount = 0;
    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, 
                                   String signature, Object value) {
        // Считаем только несинтетические поля
        if ((access & Opcodes.ACC_SYNTHETIC) == 0) {
            currentFieldCount++;
        }
        return null;
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor,
                                     String signature, String[] exceptions) {
        // Игнорируем синтетические методы и конструкторы
        boolean isABCMethod = (access & Opcodes.ACC_SYNTHETIC) == 0 && 
                              !name.equals("<init>") && !name.equals("<clinit>");
        
        // Игнорируем синтетические, статические методы и конструкторы
        boolean isOverriddenMethod = (access & Opcodes.ACC_SYNTHETIC) == 0 && 
                                    (access & Opcodes.ACC_STATIC) == 0 &&
                                    !name.equals("<init>") && !name.equals("<clinit>");
        
        if (isOverriddenMethod) {
            String methodSignature = name + descriptor;
            currentMethods.add(methodSignature);
        }
        
        if (isABCMethod) {
            return new ABCMethodVisitor(api, currentClassName, classABCMetrics);
        }
        
        return null;
    }

    @Override
    public void visitEnd() {
        ClassMetrics metrics = metricsMap.get(currentClassName);
        if (metrics != null) {
            metrics.setFieldsCount(currentFieldCount);
        }
        
        classMethods.put(currentClassName, currentMethods);
        
        List<Double> abcList = classABCMetrics.get(currentClassName);
        if (metrics != null && abcList != null && !abcList.isEmpty()) {
            double sum = 0.0;
            for (Double abc : abcList) {
                sum += abc;
            }
            metrics.setAbcMetric(sum / abcList.size());
        } else if (metrics != null) {
            metrics.setAbcMetric(0.0);
        }
        
        if (metrics != null) {
            int overriddenCount = countOverriddenMethods(currentClassName, currentMethods);
            metrics.setOverriddenMethodsCount(overriddenCount);
        }
    }

    /**
     * Считает количество методов из {@code methods}, которые уже существуют
     * в родительском классе.
     */
    private int countOverriddenMethods(String className, Set<String> methods) {
        int count = 0;
        String parent = classToParent.get(className);
        
        if (parent == null || parent.equals("java/lang/Object")) {
            return 0;
        }

        Set<String> parentMethods = classMethods.get(parent);
        if (parentMethods != null) {
            for (String method : methods) {
                if (parentMethods.contains(method)) {
                    count++;
                }
            }
        }

        return count;
    }

    /**
     * Вычисляет глубины наследования для всех классов на основе построенной иерархии.
     */
    private void finalizeDepths() {
        for (String className : metricsMap.keySet()) {
            ClassMetrics metrics = metricsMap.get(className);
            int depth = getInheritanceDepth(className);
            metrics.setDepth(depth);
        }
    }
    
    private int getInheritanceDepth(String className) {
        if (depthCache.containsKey(className)) {
            return depthCache.get(className);
        }

        int depth = calculateDepth(className, new HashSet<>());
        depthCache.put(className, depth);
        return depth;
    }

    private int calculateDepth(String className, Set<String> visited) {
        if (visited.contains(className)) {
            return 0;
        }
        visited.add(className);

        String parent = classToParent.get(className);
        
        if (parent == null || parent.equals("java/lang/Object")) {
            return 0;
        }
        return 1 + calculateDepth(parent, visited);
    }

    /**
     * Объединяет результаты всех метрик в единый список по классам.
     * Перед объединением вычисляет глубины наследования.
     */
    public List<ClassMetrics> getClassMetricsList() {
        finalizeDepths();
        return new ArrayList<>(metricsMap.values());
    }
}
