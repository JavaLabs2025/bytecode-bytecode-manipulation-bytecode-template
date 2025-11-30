package org.example.visitor;

import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import java.util.List;

import static org.objectweb.asm.Opcodes.*;

public class MethodAnalyzer extends MethodVisitor {
  int assignments;
  int conditionals;
  int invocations;

  public MethodAnalyzer(int api) {
    super(api);
  }

  @Override
  public void visitVarInsn(int opcode, int var) {
    if (List.of(ISTORE, LSTORE, FSTORE, DSTORE, ASTORE).contains(opcode)) {
      assignments++;
    }
    super.visitVarInsn(opcode, var);
  }

  @Override
  public void visitIntInsn(int opcode, int operand) {
    if (opcode == NEWARRAY) {
      invocations++;
    }
    super.visitIntInsn(opcode, operand);
  }

  @Override
  public void visitTypeInsn(int opcode, String type) {
    if (List.of(NEW, NEWARRAY).contains(opcode)) {
      invocations++;
    }
    super.visitTypeInsn(opcode, type);
  }

  @Override
  public void visitJumpInsn(int opcode, Label label) {
    conditionals++;
    super.visitJumpInsn(opcode, label);
  }


  @Override
  public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
    invocations++;
    super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
  }

  @Override
  public void visitTryCatchBlock(org.objectweb.asm.Label start, org.objectweb.asm.Label end, org.objectweb.asm.Label
    handler, String type) {
    conditionals++;
    super.visitTryCatchBlock(start, end, handler, type);
  }

  @Override
  public void visitLookupSwitchInsn(org.objectweb.asm.Label dflt, int[] keys, Label[] labels) {
    conditionals += keys.length;
    super.visitLookupSwitchInsn(dflt, keys, labels);
  }

  @Override
  public void visitTableSwitchInsn(int min, int max, Label dflt, org.objectweb.asm.Label... labels) {
    conditionals += labels.length;
    super.visitTableSwitchInsn(min, max, dflt, labels);
  }

  public MethodMetrics methodMetrics() {
    return new MethodMetrics(assignments, invocations, conditionals);
  }
}
