package org.example.misc;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ClassHierarchyBuilder extends ClassVisitor {
    private final Map<String, String> classToParent = new HashMap<>();
    private final Map<String, Integer> depthCache = new HashMap<>();

    public ClassHierarchyBuilder() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, 
                     String superName, String[] interfaces) {
        // Игнорируем интерфейсы и массивы
        if ((access & Opcodes.ACC_INTERFACE) == 0 && superName != null) {
            classToParent.put(name, superName);
        }
    }

    public Map<String, String> getClassToParent() {
        return classToParent;
    }

    public int getInheritanceDepth(String className) {
        if (depthCache.containsKey(className)) {
            return depthCache.get(className);
        }

        int depth = calculateDepth(className, new HashSet<>());
        depthCache.put(className, depth);
        return depth;
    }

    private int calculateDepth(String className, Set<String> visited) {
        if (visited.contains(className)) {
            return 0;
        }
        visited.add(className);

        String parent = classToParent.get(className);
        
        if (parent == null || parent.equals("java/lang/Object")) {
            return 0;
        }
        return 1 + calculateDepth(parent, visited);
    }
}

