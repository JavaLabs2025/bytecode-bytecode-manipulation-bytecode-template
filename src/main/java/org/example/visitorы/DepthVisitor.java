package org.example.visitorы;

import org.example.ClassMetrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;

import java.util.Map;

/**
 * {@link ClassVisitor}, который готовит метрики для расчета глубины наследования.
 * Сама глубина вычисляется позже в {@link MultiVisitor#finalizeDepths()}.
 */
public class DepthVisitor extends ClassVisitor {
    private final Map<String, ClassMetrics> metricsMap;

    /**
     * Создает визитор для подготовки метрик глубины наследования.
     */
    public DepthVisitor() {
        super(Opcodes.ASM9);
        this.metricsMap = new java.util.HashMap<>();
    }

    /**
     * Создает запись метрик для класса. Глубина наследования будет вычислена позже.
     */
    @Override
    public void visit(int version, int access, String name, String signature, 
                     String superName, String[] interfaces) {
        metricsMap.computeIfAbsent(name, ClassMetrics::new);
    }

    /**
     * Возвращает карту метрик по классам.
     */
    public Map<String, ClassMetrics> getMetricsMap() {
        return metricsMap;
    }
}

