package org.example.coverage;

import java.io.*;

public class CoverageReport {

    private int totalClasses = 0;
    private int totalMethods = 0;
    private int totalCoveredLines = 0;
    private int totalExecutableLines = 0;
    
    public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }
    public void setTotalMethods(int totalMethods) { this.totalMethods = totalMethods; }
    public void setTotalCoveredLines(int lines) { this.totalCoveredLines = lines; }
    public void setTotalExecutableLines(int lines) { this.totalExecutableLines = lines; }
    
    public void saveToFile(String filename) throws IOException {
        File file = new File(filename);
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println(toJSON());
        }
    }
    
    public void printSummary() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("COVERAGE REPORT SUMMARY");
        System.out.println("=".repeat(60));
        
        double overallCoverage = totalExecutableLines > 0 ?
            (double) totalCoveredLines / totalExecutableLines * 100 : 0.0;
        
        System.out.printf("Total Classes: %d\n", totalClasses);
        System.out.printf("Total Methods: %d\n", totalMethods);
        System.out.printf("Executable Lines: %d\n", totalExecutableLines);
        System.out.printf("Covered Lines: %d\n", totalCoveredLines);
        System.out.printf("Overall Coverage: %.2f%%\n", overallCoverage);
    }

    private String toJSON() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"summary\": {\n");
        json.append("    \"totalClasses\": ").append(totalClasses).append(",\n");
        json.append("    \"totalMethods\": ").append(totalMethods).append(",\n");
        json.append("    \"totalExecutableLines\": ").append(totalExecutableLines).append(",\n");
        json.append("    \"totalCoveredLines\": ").append(totalCoveredLines).append(",\n");
        json.append("    \"overallCoverage\": ").append(calculateOverallCoverage()).append("\n");
        json.append("  }\n");
        json.append("}");
        return json.toString();
    }
    
    private double calculateOverallCoverage() {
        return totalExecutableLines > 0 ? 
            (double) totalCoveredLines / totalExecutableLines * 100 : 0.0;
    }
}