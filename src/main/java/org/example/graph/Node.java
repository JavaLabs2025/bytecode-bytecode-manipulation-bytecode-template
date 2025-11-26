package org.example.graph;

import java.util.*;

public class Node {

    /**
     * Имя самого класса
     */
    private String className;

    /**
     * Имя класса, от которого мы непосредственно наследовались
     */
    private String superClassName;

    /**
     * Имя интерфейсов, которые мы реализуем
     */
    private Set<String> nameOfInterfaces;

    /**
     * Имена методов
     */
    private List<String> nameOfMethods;

    /**
     * Список всех классов, от которых мы наследовались (именно вся цепочка транзитивных зависимостей)
     */
    private Set<Node> superClasses = new HashSet<>();

    public Set<Node> getSuperClasses() {
        return superClasses;
    }

    public Node(String className, String superClassName, Set<String> nameOfInterfaces, List<String> nameOfMethods) {
        this.className = className;
        this.superClassName = superClassName;
        this.nameOfInterfaces = nameOfInterfaces;
        this.nameOfMethods = nameOfMethods;
    }

    public String getSuperClassName() {
        return superClassName;
    }

    public void setSuperClassName(String superClassName) {
        this.superClassName = superClassName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Set<String> getNameOfInterfaces() {
        return nameOfInterfaces;
    }

    public void setNameOfInterfaces(Set<String> nameOfInterfaces) {
        this.nameOfInterfaces = nameOfInterfaces;
    }

    public List<String> getNameOfMethods() {
        return nameOfMethods;
    }

    public void setNameOfMethods(List<String> nameOfMethods) {
        this.nameOfMethods = nameOfMethods;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Node node = (Node) o;
        return Objects.equals(className, node.className);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(className);
    }

}
