package org.example.coverage;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;

import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;

public class CoverageTransformer implements ClassFileTransformer {

    @Override
    public byte[] transform(ClassLoader loader, String className,
                           Class<?> classBeingRedefined,
                           ProtectionDomain protectionDomain,
                           byte[] classfileBuffer) {
        // Пропускаем системные классы
        if (isSystemClass(className)) {
            return classfileBuffer;
        }

        try {
            ClassReader cr = new ClassReader(classfileBuffer);
            ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
            ClassVisitor cv = new CoverageClassVisitor(cw, className);
            cr.accept(cv, ClassReader.EXPAND_FRAMES);
            return cw.toByteArray();
        } catch (Exception e) {
            System.err.println("[CoverageTransformer] Error instrumenting " + className + ": " + e.getMessage());
            return classfileBuffer;
        }
    }

    private boolean isSystemClass(String className) {
        return className.startsWith("java/") ||
                className.startsWith("sun/") ||
                className.startsWith("jdk/") ||
                className.startsWith("com/sun/") ||
                className.startsWith("org/example/coverage/");
    }
}