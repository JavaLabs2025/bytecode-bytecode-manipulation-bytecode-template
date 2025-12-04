package org.example.visitorы;

import org.example.ClassMetrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Композитный {@link ClassVisitor}, который делегирует события нескольким
 * специализированным визиторам и затем объединяет их метрики по классам.
 */
public class MultiVisitor extends ClassVisitor {
    private final DepthVisitor depthVisitor;
    private final ABCMetricVisitor abcVisitor;
    private final OverriddenMethodsVisitor overriddenVisitor;
    private final FieldsCounterVisitor fieldsVisitor;

    /**
     * Создает комбинированный визитор поверх переданных визиторов метрик.
     */
    public MultiVisitor(
            DepthVisitor depthVisitor,
            ABCMetricVisitor abcVisitor,
            OverriddenMethodsVisitor overriddenVisitor,
            FieldsCounterVisitor fieldsVisitor) {
        super(Opcodes.ASM9);
        this.depthVisitor = depthVisitor;
        this.abcVisitor = abcVisitor;
        this.overriddenVisitor = overriddenVisitor;
        this.fieldsVisitor = fieldsVisitor;
    }

    /**
     * Передает информацию о классе всем внутренним визиторам,
     * исключая интерфейсы.
     */
    @Override
    public void visit(int version, int access, String name, String signature, 
                     String superName, String[] interfaces) {
        // Игнорируем интерфейсы
        if ((access & Opcodes.ACC_INTERFACE) != 0) {
            return;
        }
        
        depthVisitor.visit(version, access, name, signature, superName, interfaces);
        abcVisitor.visit(version, access, name, signature, superName, interfaces);
        overriddenVisitor.visit(version, access, name, signature, superName, interfaces);
        fieldsVisitor.visit(version, access, name, signature, superName, interfaces);
    }

    /**
     * Делегирует обработку полей визитору подсчета полей.
     */
    @Override
    public org.objectweb.asm.FieldVisitor visitField(int access, String name, String descriptor, 
                                                     String signature, Object value) {
        fieldsVisitor.visitField(access, name, descriptor, signature, value);
        return null;
    }

    /**
     * Делегирует обработку методов визиторам ABC-метрики и
     * подсчета переопределенных методов.
     */
    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                       String signature, String[] exceptions) {
        MethodVisitor abcMethodVisitor = abcVisitor.visitMethod(access, name, descriptor, signature, exceptions);
        overriddenVisitor.visitMethod(access, name, descriptor, signature, exceptions);
        return abcMethodVisitor;
    }

    /**
     * Завершает работу всех внутренних визиторов.
     */
    @Override
    public void visitEnd() {
        depthVisitor.visitEnd();
        abcVisitor.visitEnd();
        overriddenVisitor.visitEnd();
        fieldsVisitor.visitEnd();
    }

    /**
     * Объединяет результаты всех визиторов в единый список метрик по классам.
     */
    public List<ClassMetrics> getClassMetricsList() {
        Map<String, ClassMetrics> depthMap = depthVisitor.getMetricsMap();
        Map<String, ClassMetrics> abcMap = abcVisitor.getMetricsMap();
        Map<String, ClassMetrics> overriddenMap = overriddenVisitor.getMetricsMap();
        Map<String, ClassMetrics> fieldsMap = fieldsVisitor.getMetricsMap();

        List<ClassMetrics> result = new ArrayList<>();
        
        Set<String> allClasses = new HashSet<>();
        allClasses.addAll(depthMap.keySet());
        allClasses.addAll(abcMap.keySet());
        allClasses.addAll(overriddenMap.keySet());
        allClasses.addAll(fieldsMap.keySet());

        for (String className : allClasses) {
            ClassMetrics metrics = new ClassMetrics(className);
            
            ClassMetrics depthMetrics = depthMap.get(className);
            if (depthMetrics != null) {
                metrics.setDepth(depthMetrics.getDepth());
            }
            
            ClassMetrics abcMetrics = abcMap.get(className);
            if (abcMetrics != null) {
                metrics.setAbcMetric(abcMetrics.getAbcMetric());
            }
            
            ClassMetrics overriddenMetrics = overriddenMap.get(className);
            if (overriddenMetrics != null) {
                metrics.setOverriddenMethodsCount(overriddenMetrics.getOverriddenMethodsCount());
            }
            
            ClassMetrics fieldsMetrics = fieldsMap.get(className);
            if (fieldsMetrics != null) {
                metrics.setFieldsCount(fieldsMetrics.getFieldsCount());
            }
            
            result.add(metrics);
        }

        return result;
    }
}

