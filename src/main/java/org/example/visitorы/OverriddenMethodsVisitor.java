package org.example.visitorы;

import org.example.ClassMetrics;
import org.example.misc.ClassHierarchyBuilder;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * {@link ClassVisitor}, который определяет количество методов,
 * переопределяющих методы родительских классов.
 */
public class OverriddenMethodsVisitor extends ClassVisitor {
    private final ClassHierarchyBuilder hierarchyBuilder;
    private final Map<String, ClassMetrics> metricsMap;
    private final Map<String, Set<String>> classMethods = new HashMap<>();
    private String currentClassName;
    private java.util.Set<String> currentMethods = new java.util.HashSet<>();

    /**
     * Создает визитор подсчета переопределенных методов.
     *
     * @param hierarchyBuilder построитель иерархии классов для поиска родителей
     */
    public OverriddenMethodsVisitor(ClassHierarchyBuilder hierarchyBuilder) {
        super(Opcodes.ASM9);
        this.hierarchyBuilder = hierarchyBuilder;
        this.metricsMap = new HashMap<>();
    }

    /**
     * Подготавливает коллекции для обработки нового класса.
     * Интерфейсы игнорируются.
     */
    @Override
    public void visit(int version, int access, String name, String signature, 
                     String superName, String[] interfaces) {
        // Игнорируем интерфейсы
        if ((access & Opcodes.ACC_INTERFACE) != 0) {
            return;
        }
        
        currentClassName = name;
        currentMethods = new java.util.HashSet<>();
        metricsMap.computeIfAbsent(name, ClassMetrics::new);
    }

    /**
     * Фиксирует сигнатуры пользовательских методов (не синтетических,
     * не конструкторов, не статических) для дальнейшего сравнения с родителями.
     */
    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, 
                                     String signature, String[] exceptions) {
        // Игнорируем автогенерируемые методы, конструкторы и статические методы
        if ((access & Opcodes.ACC_SYNTHETIC) != 0 || 
            (access & Opcodes.ACC_STATIC) != 0 ||
            name.equals("<init>") || name.equals("<clinit>")) {
            return null;
        }

        String methodSignature = name + descriptor;
        currentMethods.add(methodSignature);
        
        return null;
    }

    /**
     * После обхода всех методов класса вычисляет количество переопределенных
     * методов и сохраняет результат в {@link ClassMetrics}.
     */
    @Override
    public void visitEnd() {
        classMethods.put(currentClassName, currentMethods);
        int overriddenCount = countOverriddenMethods(currentClassName, currentMethods);
        
        ClassMetrics metrics = metricsMap.get(currentClassName);
        if (metrics != null) {
            metrics.setOverriddenMethodsCount(overriddenCount);
        }
    }

    /**
     * Считает количество методов из {@code methods}, которые уже существуют
     * в родительском классе.
     */
    private int countOverriddenMethods(String className, Set<String> methods) {
        int count = 0;
        Map<String, String> classToParent = hierarchyBuilder.getClassToParent();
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

    public Map<String, ClassMetrics> getMetricsMap() {
        return metricsMap;
    }
}

