package org.example.metrics;


public class ABCMetrics {
    private int assignments = 0;
    private int branches = 0;
    private int conditions = 0;

    public int getAssignments() {
        return assignments;
    }

    public void setAssignments(int assignments) {
        this.assignments = assignments;
    }

    public int getBranches() {
        return branches;
    }

    public void setBranches(int branches) {
        this.branches = branches;
    }

    public int getConditions() {
        return conditions;
    }

    public void setConditions(int conditions) {
        this.conditions = conditions;
    }

    public double getAbc() {
        return Math.sqrt(assignments*assignments + branches*branches + conditions*conditions);
    }
}
