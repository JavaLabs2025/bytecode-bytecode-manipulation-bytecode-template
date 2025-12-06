package org.example.coverage;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.HashMap;
import java.util.Map;

class CoverageClassVisitor extends ClassVisitor {

    private final String className;
    private final Map<Integer, String> lineMapping = new HashMap<>();
    
    public CoverageClassVisitor(ClassVisitor cv, String className) {
        super(Opcodes.ASM9, cv);
        this.className = className;
    }

    @Override
    public void visitSource(String source, String debug) {
        super.visitSource(source, debug);
    }

    @Override
    public MethodVisitor visitMethod(int access, String name,
                                     String descriptor,
                                     String signature, String[] exceptions) {
        
        MethodVisitor mv = super.visitMethod(access, name, descriptor, 
                                           signature, exceptions);
        
        // Пропускаем конструкторы и статические блоки инициализации
        if (name.equals("<init>") || name.equals("<clinit>")) {
            return mv;
        }
        
        return new CoverageMethodVisitor(mv, className, name, descriptor, lineMapping);
    }
    
    @Override
    public void visitEnd() {
        // Сохраняем маппинг строк для этого класса
        CoverageCollector.getInstance().registerLineMapping(className, lineMapping);
        super.visitEnd();
    }
}