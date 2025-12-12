package org.example.visitorы;

import org.objectweb.asm.*;

import static org.objectweb.asm.Opcodes.ASM8;

/**
 * Простой {@link ClassVisitor}, который печатает структуру класса:
 * имя, поля и методы. Используется для отладки и демонстрации работы ASM.
 */
public class ClassPrinter extends ClassVisitor {
    /**
     * Создает визитор печати структуры класса.
     */
    public ClassPrinter() {
        super(ASM8);
    }

    /**
     * Печатает заголовок класса и его родителя.
     */
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        System.out.println("\n" + name + " extends " + superName + " {");
    }

    public void visitSource(String source, String debug) {
    }

    public void visitOuterClass(String owner, String name, String desc) {
    }

    public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
        return null;
    }

    public void visitAttribute(Attribute attr) {
    }

    public void visitInnerClass(String name, String outerName, String innerName, int access) {
    }

    /**
     * Печатает объявление поля.
     */
    public FieldVisitor visitField(int access, String name, String desc, String signature, Object value) {
        System.out.println(" " + desc + " " + name);
        return null;
    }

    /**
     * Печатает сигнатуру метода.
     */
    public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
        System.out.println(" " + name + desc);
        return null;
    }

    /**
     * Закрывает вывод класса фигурной скобкой.
     */
    public void visitEnd() {
        System.out.println("}");
    }
}

