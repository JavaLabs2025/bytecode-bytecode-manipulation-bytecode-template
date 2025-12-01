package org.example.service;

import org.example.model.MethodMetrics;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.EnumSet;
import java.util.Set;

/**
 * @see <a href=https://asm.ow2.io/javadoc/org/objectweb/asm/MethodVisitor.html>org.objectweb.asm.ClassVisitor docs
 */
public class MethodAnalyzerService extends MethodVisitor {

    private final MethodMetrics methodMetrics;

    public MethodAnalyzerService(MethodMetrics methodMetrics) {
        super(Opcodes.ASM9);
        this.methodMetrics = methodMetrics;
    }

    // Visits a local variable instruction.
    @Override
    public void visitVarInsn(int opcode, int varIndex) {
        if (opcode >= Opcodes.ISTORE && opcode <= Opcodes.ASTORE) {
            methodMetrics.setAssignments(methodMetrics.getAbcMetric().getAssignments() + 1);
        }
        super.visitVarInsn(opcode, varIndex);
    }

    // Visits a jump instruction.
    @Override
    public void visitJumpInsn(int opcode, Label label) {
        methodMetrics.setBranches(methodMetrics.getAbcMetric().getBranches() + 1);
        if (
                (opcode >= Opcodes.IFEQ && opcode <= Opcodes.IF_ACMPNE) ||
                        opcode == Opcodes.IFNONNULL ||
                        opcode == Opcodes.IFNULL ||
                        opcode == Opcodes.GOTO ||
                        opcode == Opcodes.JSR
        ) {
            methodMetrics.setConditions(methodMetrics.getAbcMetric().getConditions() + 1);
        }
        super.visitJumpInsn(opcode, label);
    }

    @Override
    public void visitEnd() {
        var a = methodMetrics.getAbcMetric().getAssignments();
        var b = methodMetrics.getAbcMetric().getBranches();
        var c = methodMetrics.getAbcMetric().getConditions();
        methodMetrics.setMetricValue(Math.sqrt(a * a + b * b + c * c));
        super.visitEnd();
    }
}
