package org.example.visitor;

import org.example.util.Metrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.objectweb.asm.Opcodes.ASM8;
import static org.objectweb.asm.Opcodes.ASM9;

public class ClassCalculateMetrics extends ClassVisitor {

    private Metrics metrics;

    public ClassCalculateMetrics() {
        super(ASM9);
        metrics = new Metrics();
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {

        metrics.setClassName(name);
        metrics.setSuperClassName(superName);
        metrics.setNameOfInterfaces(new HashSet<>(Arrays.asList(interfaces)));

    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {

        metrics.increaseCountOfFields();
        return null;
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        metrics.increaseCountOfMethods();

        // Здесь мы хотим получить сигнатуру метода без возвращаемого значения (оно не входит в неё)
        // Например bubbleSort([II) = bubbleSort(int[] arr, int n)
        String signatureMethod = name + descriptor.substring(descriptor.indexOf('('), descriptor.lastIndexOf(')') + 1);

        if(!signatureMethod.equals("<init>")) {
            metrics.getNameOfMethods().add(signatureMethod);
        }

        return new ABCMetrics(metrics);

    }

    public Metrics getMetrics() {
        return metrics;
    }
}
