package org.example.visitor;

import org.objectweb.asm.*;

import java.util.*;

import static org.objectweb.asm.Opcodes.*;

public class ClassAnalyzer extends ClassVisitor {
  private String name;
  private String superName;
  private Boolean isInterface;
  private HashSet<String> interfaces;
  private final List<MethodSignature> methods = new ArrayList<>();
  private final List<String> fields = new ArrayList<>();
  private final MethodAnalyzer methodAnalyzer = new MethodAnalyzer(ASM8);

  public ClassAnalyzer() {
    super(ASM8);
  }

  @Override
  public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
    this.name = name;
    this.superName = superName;
    this.interfaces = new HashSet<>(List.of(interfaces));
    this.isInterface = (access & Opcodes.ACC_INTERFACE) != 0;

    var interfacesAsString = String.join(", ", interfaces);
    if (!interfacesAsString.isEmpty()) {
      interfacesAsString = "implements " + interfacesAsString;
    }
    System.out.printf("\n %s extends %s %s {%n", name, superName, interfacesAsString);
  }

  @Override
  public FieldVisitor visitField(int access, String name, String desc, String signature, Object value) {
    System.out.println(" " + desc + " " + name);
    fields.add(name);
    return null;
  }

  @Override
  public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
    System.out.println(" " + name + desc);
    if (!Objects.equals(name, "<init>")) {
      methods.add(new MethodSignature(name, desc));
    }
    return methodAnalyzer;
  }

  @Override
  public void visitEnd() {
    System.out.println("}");
  }

  public ClassInfo toClassInfo() {
    return new ClassInfo(
      name,
      isInterface,
      superName,
      interfaces,
      methods,
      fields,
      methodAnalyzer.methodMetrics()
    );
  }
}

