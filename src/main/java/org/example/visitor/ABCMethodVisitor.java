package org.example.visitor;

import java.util.function.Consumer;

import org.example.model.MethodInfo;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import static org.objectweb.asm.Opcodes.ASTORE;
import static org.objectweb.asm.Opcodes.GOTO;
import static org.objectweb.asm.Opcodes.ISTORE;
import static org.objectweb.asm.Opcodes.JSR;

public class ABCMethodVisitor extends MethodVisitor {

    private final String name;
    private final String descriptor;
    private final int access;
    private final Consumer<MethodInfo> onComplete;
    private int assignments = 0;
    private int branches = 0;
    private int conditions = 0;

    public ABCMethodVisitor(int apiVersion, String name, String descriptor, int access,
                            Consumer<MethodInfo> onComplete) {
        super(apiVersion);
        this.name = name;
        this.descriptor = descriptor;
        this.access = access;
        this.onComplete = onComplete;
    }

    @Override
    public void visitVarInsn(int opcode, int varIndex) {
        if (opcode >= ISTORE && opcode <= ASTORE) {
            assignments++;
        }
        super.visitVarInsn(opcode, varIndex);
    }

    @Override
    public void visitIincInsn(int varIndex, int increment) {
        assignments++;
        super.visitIincInsn(varIndex, increment);
    }

    @Override
    public void visitJumpInsn(int opcode, Label label) {
        branches++;

        if (opcode != GOTO && opcode != JSR) {
            conditions++;
        }
        super.visitJumpInsn(opcode, label);
    }

    @Override
    public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
        branches++;
        conditions += labels.length;
        super.visitTableSwitchInsn(min, max, dflt, labels);
    }

    @Override
    public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
        branches++;
        conditions += labels.length;
        super.visitLookupSwitchInsn(dflt, keys, labels);
    }

    @Override
    public void visitEnd() {
        MethodInfo result = new MethodInfo(
                name,
                descriptor,
                access,
                assignments,
                branches,
                conditions
        );
        onComplete.accept(result);
        super.visitEnd();
    }
}

