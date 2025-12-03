package org.example.model;

import static org.objectweb.asm.Opcodes.ACC_BRIDGE;
import static org.objectweb.asm.Opcodes.ACC_FINAL;
import static org.objectweb.asm.Opcodes.ACC_PRIVATE;
import static org.objectweb.asm.Opcodes.ACC_STATIC;

public record MethodInfo(
        String name,
        String descriptor,
        int accessFlags,
        int assignments,
        int branches,
        int conditions
) {
    public boolean isConstructor() {
        return "<init>".equals(name);
    }

    public boolean isStaticInitializer() {
        return "<clinit>".equals(name);
    }

    public boolean isStatic() {
        return hasFlag(ACC_STATIC);
    }

    public boolean isPrivate() {
        return hasFlag(ACC_PRIVATE);
    }

    public boolean isFinal() {
        return hasFlag(ACC_FINAL);
    }

    public boolean isBridge() {
        return hasFlag(ACC_BRIDGE);
    }

    public boolean isOverrideable() {
        return !isConstructor() && !isStaticInitializer() && !isStatic() && !isPrivate() && !isFinal();
    }

    public boolean canBeOverride() {
        return !isConstructor() && !isStaticInitializer() && !isStatic() && !isPrivate() && !isBridge();
    }

    private boolean hasFlag(int flag) {
        return (accessFlags & flag) != 0;
    }
}

