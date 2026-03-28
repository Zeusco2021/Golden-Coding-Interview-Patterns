package org.golden;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class LogDeduplicationExample {
    // Mantener logs únicos en orden de ocurrencia
    static class UniqueLogCollector {
        private final LinkedHashSet<String> logs = new LinkedHashSet<>();
        private final int maxLogs;

        public UniqueLogCollector(int maxLogs) {
            this.maxLogs = maxLogs;
        }

        public void addLog(String log) {
            if (logs.contains(log)) {
                // Si ya existe, mantener orden (no reinsertar)
                return;
            }

            if (logs.size() >= maxLogs) {
                // Remover log más antiguo
                String oldest = logs.iterator().next();
                logs.remove(oldest);
            }

            logs.add(log);
        }

        public List<String> getLogsInOrder() {
            return new ArrayList<>(logs);
        }

        public void printErrorSummary() {
            System.out.println("=== Unique Error Logs ===");
            int index = 1;
            for (String log : logs) {
                System.out.println(index++ + ". " + log);
            }
        }
    }

    public static void main(String[] args) {
        UniqueLogCollector collector = new UniqueLogCollector(5);

        // Simular logs duplicados
        collector.addLog("Connection timeout to DB");
        collector.addLog("OutOfMemoryError in heap");
        collector.addLog("Connection timeout to DB");  // Duplicado
        collector.addLog("NullPointerException in service");
        collector.addLog("Connection timeout to DB");  // Duplicado
        collector.addLog("Disk space low");
        collector.addLog("GC overhead limit exceeded");

        collector.printErrorSummary();
        // Mantiene orden único de primera ocurrencia
    }
}
