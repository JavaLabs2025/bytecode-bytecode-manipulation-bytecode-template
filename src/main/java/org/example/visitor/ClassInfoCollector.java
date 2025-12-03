package org.example.visitor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.example.model.ClassInfo;
import org.example.model.MethodInfo;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;

import static org.objectweb.asm.Opcodes.ASM9;

public class ClassInfoCollector extends ClassVisitor {

    private String name;
    private String superName;
    private List<String> interfaces;
    private int access;
    private int fieldCount = 0;
    private final List<MethodInfo> methods = new ArrayList<>();

    public ClassInfoCollector() {
        super(ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature,
                      String superName, String[] interfaces) {
        this.name = name;
        this.superName = superName;
        this.access = access;
        this.interfaces = interfaces != null ? Arrays.asList(interfaces) : Collections.emptyList();
        super.visit(version, access, name, signature, superName, interfaces);
    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor,
                                   String signature, Object value) {
        fieldCount++;
        return super.visitField(access, name, descriptor, signature, value);
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor,
                                     String signature, String[] exceptions) {
        return new ABCMethodVisitor(api, name, descriptor, access, methods::add);
    }

    public ClassInfo getResult() {
        return new ClassInfo(
                name,
                superName,
                interfaces,
                access,
                fieldCount,
                List.copyOf(methods)
        );
    }
}

