package org.example.coverage;

import java.io.IOException;
import java.lang.instrument.*;

public class LineCoverageAgent {
    private static final CoverageCollector collector = CoverageCollector.getInstance();
    
    public static void premain(String agentArgs, Instrumentation inst) {
        System.out.println("[LineCoverageAgent] Starting...");

        inst.addTransformer(new CoverageTransformer(), true);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("[LineCoverageAgent] Saving coverage report...");
            CoverageReport report = collector.generateReport();
            try {
                report.saveToFile("coverage-report.json");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            report.printSummary();
        }));
    }
}