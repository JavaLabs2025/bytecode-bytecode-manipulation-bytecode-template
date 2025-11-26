package org.example.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Metrics {

    /**
     * Операции присваивания переменной (=, +=, -=, *=, ++, --, ...)
     */
    private int a;

    /**
     * Вызовы методов
     */
    private int b;

    /**
     * Логические условия и операторы сравнения
     */
    private int c;
    private int countOfFields;
    private int countOfMethods;
    private List<String> nameOfMethods = new ArrayList<String>();
    private String superClassName;
    private String className;
    private Set<String> nameOfInterfaces = new HashSet<>();

    public void increaseCountOfFields() {
        countOfFields++;
    }

    public void increaseCountOfMethods() {
        countOfMethods++;
    }

    public int getA() {
        return a;
    }

    public void setA(int a) {
        this.a = a;
    }

    public int getB() {
        return b;
    }

    public void setB(int b) {
        this.b = b;
    }

    public int getC() {
        return c;
    }

    public void setC(int c) {
        this.c = c;
    }

    public int getCountOfFields() {
        return countOfFields;
    }

    public void setCountOfFields(int countOfFields) {
        this.countOfFields = countOfFields;
    }

    public int getCountOfMethods() {
        return countOfMethods;
    }

    public void setCountOfMethods(int countOfMethods) {
        this.countOfMethods = countOfMethods;
    }

    public List<String> getNameOfMethods() {
        return nameOfMethods;
    }

    public void setNameOfMethods(List<String> nameOfMethods) {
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

    public void increaseA() {
        a++;
    }

    public void increaseB() {
        b++;
    }

    public void increaseC() {
        c++;
    }
}
