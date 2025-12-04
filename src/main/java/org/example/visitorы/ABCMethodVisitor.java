package org.example.visitorы;

import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.List;
import java.util.Map;

/**
 * {@link MethodVisitor}, который подсчитывает компоненты ABC-метрики
 * (assignments, branches, conditions) для одного метода.
 */
class ABCMethodVisitor extends MethodVisitor {
    private final String className;
    private final Map<String, List<Double>> classABCMetrics;
    private int assignments = 0;
    private int branches = 0;
    private int conditions = 0;

    /**
     * Создает визитор для одного метода.
     *
     * @param api             версия ASM API
     * @param className       имя класса-владельца метода
     * @param classABCMetrics накопитель ABC-метрик по классам
     */
    public ABCMethodVisitor(int api, String className, Map<String, List<Double>> classABCMetrics) {
        super(api);
        this.className = className;
        this.classABCMetrics = classABCMetrics;
    }

    /**
     * Обрабатывает инструкции работы с локальными переменными и учитывает сохранения (store).
     */
    @Override
    public void visitVarInsn(int opcode, int var) {
        if (opcode == Opcodes.ISTORE || opcode == Opcodes.LSTORE ||
            opcode == Opcodes.FSTORE || opcode == Opcodes.DSTORE ||
            opcode == Opcodes.ASTORE) {
            assignments++;
        }
    }

    /**
     * Обрабатывает инструкцию инкремента локальной переменной как присваивание.
     */
    @Override
    public void visitIincInsn(int var, int increment) {
        assignments++;
    }

    /**
     * Обрабатывает условные и безусловные переходы, разделяя их на ветвления и условия.
     */
    @Override
    public void visitJumpInsn(int opcode, Label label) {
        if (opcode == Opcodes.GOTO || opcode == Opcodes.JSR) {
            branches++;
        }
        else if (opcode == Opcodes.IFEQ || opcode == Opcodes.IFNE ||
                 opcode == Opcodes.IFLT || opcode == Opcodes.IFGE ||
                 opcode == Opcodes.IFGT || opcode == Opcodes.IFLE ||
                 opcode == Opcodes.IF_ICMPEQ || opcode == Opcodes.IF_ICMPNE ||
                 opcode == Opcodes.IF_ICMPLT || opcode == Opcodes.IF_ICMPGE ||
                 opcode == Opcodes.IF_ICMPGT || opcode == Opcodes.IF_ICMPLE ||
                 opcode == Opcodes.IF_ACMPEQ || opcode == Opcodes.IF_ACMPNE ||
                 opcode == Opcodes.IFNULL || opcode == Opcodes.IFNONNULL) {
            conditions++;
        }
    }

    /**
     * Обрабатывает табличный switch как одну ветку и одно условие.
     */
    @Override
    public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
        branches++;
        conditions++;
    }

    /**
     * Обрабатывает switch с произвольными ключами как одну ветку и одно условие.
     */
    @Override
    public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
        branches++;
        conditions++;
    }

    /**
     * Обрабатывает простые инструкции, в частности {@code RET} как ветвление.
     */
    @Override
    public void visitInsn(int opcode) {
        if (opcode == Opcodes.RET) {
            branches++;
        }
    }

    /**
     * В конце метода вычисляет итоговую ABC-метрику и сохраняет её для соответствующего класса.
     */
    @Override
    public void visitEnd() {
        // sqrt(A^2 + B^2 + C^2)
        double abc = Math.sqrt(assignments * assignments + branches * branches + conditions * conditions);

        List<Double> abcList = classABCMetrics.get(className);
        if (abcList != null) {
            abcList.add(abc);
        }
    }
}


