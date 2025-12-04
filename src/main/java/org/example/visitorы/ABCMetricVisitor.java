package org.example.visitorы;

import org.example.ClassMetrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.HashMap;
import java.util.Map;

/**
 * {@link ClassVisitor}, который вычисляет ABC-метрику для методов классов
 * (Assignments, Branches, Conditions) и агрегирует её по классам.
 */
public class ABCMetricVisitor extends ClassVisitor {
    private final Map<String, ClassMetrics> metricsMap;
    private String currentClassName;
    private final Map<String, java.util.List<Double>> classABCMetrics = new HashMap<>();

    public ABCMetricVisitor() {
        super(Opcodes.ASM9);
        this.metricsMap = new HashMap<>();
    }

    /**
     * Вызывается для каждого посещаемого класса.
     * Пропускает интерфейсы и инициализирует накопители метрик.
     */
    @Override
    public void visit(int version, int access, String name, String signature, 
                     String superName, String[] interfaces) {
        // Игнорируем интерфейсы
        if ((access & Opcodes.ACC_INTERFACE) != 0) {
            return;
        }
        
        currentClassName = name;
        metricsMap.computeIfAbsent(name, ClassMetrics::new);
        classABCMetrics.put(name, new java.util.ArrayList<>());
    }

    /**
     * Вызывается для каждого метода класса.
     * Возвращает {@link MethodVisitor}, который считает ABC-метрику по инструкциям метода.
     */
    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, 
                                     String signature, String[] exceptions) {
        // Игнорируем автогенерируемые методы и конструкторы классов
        if ((access & Opcodes.ACC_SYNTHETIC) != 0 || 
            name.equals("<init>") || name.equals("<clinit>")) {
            return null;
        }
        
        return new ABCMethodVisitor(api, currentClassName, classABCMetrics);
    }

    /**
     * Завершает обработку текущего класса и вычисляет среднее значение ABC-метрики по его методам.
     */
    @Override
    public void visitEnd() {
        ClassMetrics metrics = metricsMap.get(currentClassName);
        if (metrics != null) {
            java.util.List<Double> abcList = classABCMetrics.get(currentClassName);
            if (abcList != null && !abcList.isEmpty()) {
                double sum = 0.0;
                for (Double abc : abcList) {
                    sum += abc;
                }
                metrics.setAbcMetric(sum / abcList.size());
            } else {
                metrics.setAbcMetric(0.0);
            }
        }
    }

    public Map<String, ClassMetrics> getMetricsMap() {
        return metricsMap;
    }
}
