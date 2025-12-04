package org.example.visitorы;

import org.example.ClassMetrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Opcodes;

import java.util.HashMap;
import java.util.Map;

/**
 * {@link ClassVisitor}, который считает количество полей в каждом классе,
 * игнорируя синтетические поля.
 */
public class FieldsCounterVisitor extends ClassVisitor {
    private final Map<String, ClassMetrics> metricsMap;
    private String currentClassName;
    private int fieldCount = 0;

    /**
     * Создает визитор подсчета полей.
     */
    public FieldsCounterVisitor() {
        super(Opcodes.ASM9);
        this.metricsMap = new HashMap<>();
    }

    /**
     * Инициализирует счетчики для очередного класса.
     * Интерфейсы не учитываются.
     */
    @Override
    public void visit(int version, int access, String name, String signature, 
                     String superName, String[] interfaces) {
        // Игнорируем интерфейсы
        if ((access & Opcodes.ACC_INTERFACE) != 0) {
            return;
        }
        
        currentClassName = name;
        fieldCount = 0;
        metricsMap.computeIfAbsent(name, ClassMetrics::new);
    }

    /**
     * Обрабатывает объявление поля и увеличивает счетчик
     * для несинтетических полей.
     */
    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, 
                                   String signature, Object value) {
        // Игнорируем автогенерируемые поля (например, для внутренних классов)
        if ((access & Opcodes.ACC_SYNTHETIC) == 0) {
            fieldCount++;
        }
        return null;
    }

    /**
     * Сохраняет итоговое количество полей в {@link ClassMetrics} для класса.
     */
    @Override
    public void visitEnd() {
        ClassMetrics metrics = metricsMap.get(currentClassName);
        if (metrics != null) {
            metrics.setFieldsCount(fieldCount);
        }
    }

    /**
     * Возвращает карту метрик по классам.
     */
    public Map<String, ClassMetrics> getMetricsMap() {
        return metricsMap;
    }
}

