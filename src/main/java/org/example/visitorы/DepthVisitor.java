package org.example.visitorы;

import org.example.ClassMetrics;
import org.example.misc.ClassHierarchyBuilder;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;

import java.util.Map;

/**
 * {@link ClassVisitor}, который рассчитывает глубину наследования
 * для каждого класса на основе построенной иерархии.
 */
public class DepthVisitor extends ClassVisitor {
    private final ClassHierarchyBuilder hierarchyBuilder;
    private final Map<String, ClassMetrics> metricsMap;

    /**
     * Создает визитор вычисления глубины наследования.
     *
     * @param hierarchyBuilder построитель иерархии классов
     */
    public DepthVisitor(ClassHierarchyBuilder hierarchyBuilder) {
        super(Opcodes.ASM9);
        this.hierarchyBuilder = hierarchyBuilder;
        this.metricsMap = new java.util.HashMap<>();
    }

    /**
     * Для каждого класса запрашивает глубину наследования у
     * {@link ClassHierarchyBuilder} и сохраняет её в {@link ClassMetrics}.
     */
    @Override
    public void visit(int version, int access, String name, String signature, 
                     String superName, String[] interfaces) {
        // Игнорируем интерфейсы
        if ((access & Opcodes.ACC_INTERFACE) != 0) {
            return;
        }
        
        ClassMetrics metrics = metricsMap.computeIfAbsent(name, ClassMetrics::new);
        int depth = hierarchyBuilder.getInheritanceDepth(name);
        metrics.setDepth(depth);
    }

    /**
     * Возвращает карту метрик по классам.
     */
    public Map<String, ClassMetrics> getMetricsMap() {
        return metricsMap;
    }
}

