package org.example.service;

import lombok.extern.slf4j.Slf4j;
import org.example.model.ClassMetrics;
import org.example.model.JarFileMetrics;
import org.example.model.MethodMetrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * @see <a href=https://asm.ow2.io/javadoc/org/objectweb/asm/ClassVisitor.html>org.objectweb.asm.ClassVisitor docs
 */
@Slf4j
public class ClassAnalyzerService extends ClassVisitor {
    private final ClassMetrics classMetrics;
    private final JarFileMetrics jarFileMetrics;

    public ClassAnalyzerService(JarFileMetrics jarFileMetrics) {
        super(Opcodes.ASM9);
        this.jarFileMetrics = jarFileMetrics;
        this.classMetrics = new ClassMetrics();
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        classMetrics.setName(name);
        classMetrics.setParentClassName(superName);
        super.visit(version, access, name, signature, superName, interfaces);
    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
        classMetrics.setFieldCount(classMetrics.getFieldCount() + 1);
        return super.visitField(access, name, descriptor, signature, value);
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        var methodMetrics = new MethodMetrics();
        methodMetrics.setSignature(signature);
        classMetrics.addMetrics(methodMetrics);
        return new MethodAnalyzerService(methodMetrics);
    }

    @Override
    public void visitEnd() {
        jarFileMetrics.addClassNameToParentName(classMetrics.getName(), classMetrics.getParentClassName());
        jarFileMetrics.addClassNameToMethodsSignatures(
                classMetrics.getName(),
                classMetrics.getMethodMetrics().stream()
                        .map(MethodMetrics::getSignature)
                        .toList()
        );
        jarFileMetrics.addClassNameToClassMetrics(classMetrics);
        super.visitEnd();
    }
}
