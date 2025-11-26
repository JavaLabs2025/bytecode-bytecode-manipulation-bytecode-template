package org.example.visitor;

import org.example.util.Metrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import static org.objectweb.asm.Opcodes.ASM8;
import static org.objectweb.asm.Opcodes.ASM9;

public class ABCMetrics extends MethodVisitor {

    private Metrics metrics;


    public ABCMetrics(Metrics metrics) {
        super(ASM9);
        this.metrics = metrics;
    }

    /**
     * Различные присвоения значений локальным переменным
     */
    @Override
    public void visitVarInsn(int opcode, int varIndex) {

        switch (opcode) {
            case Opcodes.ISTORE, Opcodes.LSTORE, Opcodes.FSTORE, Opcodes.DSTORE, Opcodes.ASTORE -> metrics.increaseA();
        }

        super.visitVarInsn(opcode, varIndex);
    }

    /**
     * Поиск методов (включая конструкторы)
     */
    @Override
    public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
        metrics.increaseB();

        super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
    }

    /**
     * anewarray - создание массивов ссылочных типов
     * multianewarray - многомерные массивы
     */
    @Override
    public void visitTypeInsn(int opcode, String type) {
        switch (opcode) {
            case Opcodes.ANEWARRAY, Opcodes.MULTIANEWARRAY -> metrics.increaseB();
        }

        super.visitTypeInsn(opcode, type);
    }

    /**
     * Создание массивов типо int[n]
     */
    @Override
    public void visitIntInsn(int opcode, int operand) {
        if (opcode == Opcodes.NEWARRAY) {
            metrics.increaseB();
        }

        super.visitIntInsn(opcode, operand);
    }

    @Override
    public void visitJumpInsn(int opcode, Label label) {
        metrics.increaseC();

        super.visitJumpInsn(opcode, label);
    }

    @Override
    public void visitTryCatchBlock(Label start, Label end, Label handler, String type) {
        metrics.increaseC();

        super.visitTryCatchBlock(start, end, handler, type);
    }

    /**
     * Обрабатываем switch
     */
    @Override
    public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
        for (int ignored : keys)
            metrics.increaseC();

        super.visitLookupSwitchInsn(dflt, keys, labels);
    }

}
