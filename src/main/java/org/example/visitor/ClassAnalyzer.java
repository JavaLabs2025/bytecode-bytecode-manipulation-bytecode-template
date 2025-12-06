package org.example.visitor;

import org.example.metrics.ABCMetrics;
import org.example.metrics.ClassMetrics;
import org.example.metrics.Metrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class ClassAnalyzer extends ClassVisitor {
    private final Metrics metrics;
    ClassMetrics classMetrics = new ClassMetrics();

    public ClassAnalyzer(Metrics metrics) {
        super(Opcodes.ASM9);
        this.metrics = metrics;
    }

    @Override
    public void visit(int version, int access, String name,
                      String signature, String superName, String[] interfaces) {

        String className = name.replace('/', '.');
        String superClassName = null;

        if (superName != null && !superName.equals("java/lang/Object")) {
            superClassName = superName.replace('/', '.');
        }
        classMetrics.setClassName(className);
        metrics.putClassToSuperClass(className, superClassName);
        super.visit(version, access, name, signature, superName, interfaces);
    }

    @Override
    public MethodVisitor visitMethod(int access, String name,
                                     String descriptor,
                                     String signature, String[] exceptions) {
        // Не обрабатываем конструкторы и статические поля
        if (!name.equals("<init>") && !name.equals("<clinit>")) {
            ABCMetrics abcMetrics = new ABCMetrics();
            metrics.addABCMetrics(abcMetrics);
            classMetrics.addMethodMetrics(signature);
            return new ABCAnalyzer(abcMetrics);
        }

        return super.visitMethod(access, name, descriptor, signature, exceptions);
    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
        classMetrics.incrementFields();
        return super.visitField(access, name, descriptor, signature, value);
    }


    @Override
    public void visitEnd() {
        metrics.putClassMethods(
                classMetrics.getClassName(),
                classMetrics.getMethods()
        );
        metrics.putClassFields(
                classMetrics.getClassName(),
                classMetrics.getFields()
        );
        super.visitEnd();
    }
}
