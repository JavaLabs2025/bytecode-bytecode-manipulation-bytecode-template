package org.example.coverage;

import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

class CoverageMethodVisitor extends MethodVisitor {
    private final String className;
    private final String methodName;
    private final String methodDesc;
    private final Map<Integer, String> lineMapping;
    private int currentLine = -1;
    private final Set<Integer> coveredLines = new HashSet<>();

    private final Map<Integer, Label> lineLabels = new HashMap<>();
    
    public CoverageMethodVisitor(MethodVisitor mv, String className,
                                 String methodName, String methodDesc,
                                 Map<Integer, String> lineMapping) {
        super(Opcodes.ASM9, mv);
        this.className = className;
        this.methodName = methodName;
        this.methodDesc = methodDesc;
        this.lineMapping = lineMapping;
    }
    
    @Override
    public void visitLineNumber(int line, Label start) {
        currentLine = line;
        lineLabels.put(line, start);
        lineMapping.put(line, methodName);
        
        super.visitLineNumber(line, start);
    }
    
    @Override
    public void visitCode() {
        super.visitCode();
        insertMethodEntryCall();
    }
    
    @Override
    public void visitInsn(int opcode) {
        insertLineCoverageIfNeeded();
        super.visitInsn(opcode);
    }
    
    @Override
    public void visitIntInsn(int opcode, int operand) {
        insertLineCoverageIfNeeded();
        super.visitIntInsn(opcode, operand);
    }
    
    @Override
    public void visitVarInsn(int opcode, int var) {
        insertLineCoverageIfNeeded();
        super.visitVarInsn(opcode, var);
    }
    
    @Override
    public void visitTypeInsn(int opcode, String type) {
        insertLineCoverageIfNeeded();
        super.visitTypeInsn(opcode, type);
    }
    
    @Override
    public void visitFieldInsn(int opcode, String owner, 
                              String name, String descriptor) {
        insertLineCoverageIfNeeded();
        super.visitFieldInsn(opcode, owner, name, descriptor);
    }
    
    @Override
    public void visitMethodInsn(int opcode, String owner, 
                               String name, String descriptor, 
                               boolean isInterface) {
        insertLineCoverageIfNeeded();
        super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
    }
    
    @Override
    public void visitJumpInsn(int opcode, Label label) {
        insertLineCoverageIfNeeded();
        super.visitJumpInsn(opcode, label);
    }
    
    @Override
    public void visitLabel(Label label) {
        super.visitLabel(label);
    }
    
    @Override
    public void visitLdcInsn(Object value) {
        insertLineCoverageIfNeeded();
        super.visitLdcInsn(value);
    }
    
    @Override
    public void visitIincInsn(int var, int increment) {
        insertLineCoverageIfNeeded();
        super.visitIincInsn(var, increment);
    }
    
    @Override
    public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
        insertLineCoverageIfNeeded();
        super.visitTableSwitchInsn(min, max, dflt, labels);
    }
    
    @Override
    public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
        insertLineCoverageIfNeeded();
        super.visitLookupSwitchInsn(dflt, keys, labels);
    }
    
    @Override
    public void visitMultiANewArrayInsn(String descriptor, int numDimensions) {
        insertLineCoverageIfNeeded();
        super.visitMultiANewArrayInsn(descriptor, numDimensions);
    }
    
    @Override
    public void visitEnd() {
        CoverageCollector.getInstance().registerMethodLines(
            className, methodName, methodDesc, coveredLines);
        super.visitEnd();
    }
    
    private void insertLineCoverageIfNeeded() {
        if (currentLine > 0 && !coveredLines.contains(currentLine)) {
            // Вставляем вызов для отслеживания строки
            insertLineCoverageCall(currentLine);
            coveredLines.add(currentLine);
        }
    }
    
    private void insertMethodEntryCall() {
        // Вставляем вызов в начале метода
        super.visitLdcInsn(className);
        super.visitLdcInsn(methodName);
        super.visitLdcInsn(methodDesc);
        super.visitMethodInsn(Opcodes.INVOKESTATIC,
                            "org/example/coverage/CoverageCollector",
                            "methodEntered",
                            "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
                            false);
    }
    
    private void insertLineCoverageCall(int lineNumber) {
        // Вставляем вызов для регистрации покрытия строки
        super.visitLdcInsn(className);
        super.visitLdcInsn(methodName);
        super.visitLdcInsn(methodDesc);
        super.visitLdcInsn(lineNumber);
        super.visitMethodInsn(Opcodes.INVOKESTATIC,
                            "org/example/coverage/CoverageCollector",
                            "lineExecuted",
                            "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V",
                            false);
    }
}