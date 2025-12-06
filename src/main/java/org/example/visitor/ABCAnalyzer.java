package org.example.visitor;

import org.example.metrics.ABCMetrics;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.Set;

public class ABCAnalyzer extends MethodVisitor {
    private static final Set<Integer> CONDITIONAL_JUMPS = Set.of(
            Opcodes.IFEQ, Opcodes.IFNE, Opcodes.IFLT, Opcodes.IFGE, Opcodes.IFGT, Opcodes.IFLE,
            Opcodes.IF_ICMPEQ, Opcodes.IF_ICMPNE, Opcodes.IF_ICMPGE, Opcodes.IF_ICMPGT, Opcodes.IF_ICMPLE,
            Opcodes.IF_ACMPEQ, Opcodes.IF_ACMPNE, Opcodes.IFNULL, Opcodes.IFNONNULL
    );
    ABCMetrics abcMetrics;

    public ABCAnalyzer(ABCMetrics abcMetrics) {
        super(Opcodes.ASM9);
        this.abcMetrics = abcMetrics;
    }

    @Override
    public void visitVarInsn(int opcode, int var) {
        if (
                opcode == Opcodes.ISTORE ||
                        opcode == Opcodes.LSTORE ||
                        opcode == Opcodes.FSTORE ||
                        opcode == Opcodes.DSTORE ||
                        opcode == Opcodes.ASTORE
        ) {
            abcMetrics.setAssignments(abcMetrics.getAssignments() + 1);
        }
    }

    @Override
    public void visitJumpInsn(int opcode, Label label) {
        abcMetrics.setBranches(abcMetrics.getBranches() + 1);
        if (CONDITIONAL_JUMPS.contains(opcode)) {
            abcMetrics.setConditions(abcMetrics.getConditions() + 1);
        }
    }

    @Override
    public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
        abcMetrics.setBranches(abcMetrics.getBranches() + 1);
        abcMetrics.setConditions(abcMetrics.getConditions() + labels.length + 1);
    }


    @Override
    public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
        abcMetrics.setBranches(abcMetrics.getBranches() + 1);
        abcMetrics.setConditions(abcMetrics.getConditions() + labels.length + 1);
    }
}
