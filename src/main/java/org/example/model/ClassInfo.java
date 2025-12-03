package org.example.model;

import java.util.List;

import static org.objectweb.asm.Opcodes.ACC_INTERFACE;

public record ClassInfo(
        String name,
        String superName,
        List<String> interfaces,
        int accessFlags,
        int fieldCount,
        List<MethodInfo> methods
) {
    public boolean isInterface() {
        return (accessFlags & ACC_INTERFACE) != 0;
    }
}

