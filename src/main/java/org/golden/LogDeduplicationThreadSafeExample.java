package org.golden;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class LogDeduplicationThreadSafeExample {


    public static void main(String[] args) throws InterruptedException {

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

        // ---- Demostración concurrente con la versión thread-safe ----
        System.out.println("\n=== Demostración concurrente (thread-safe) ===");
        ThreadSafeUniqueLogCollector tsCollector = new ThreadSafeUniqueLogCollector(5);

        ExecutorService ex = Executors.newFixedThreadPool(4);
        String[] logs = new String[]{
                "Connection timeout to DB",
                "OutOfMemoryError in heap",
                "NullPointerException in service",
                "Disk space low",
                "GC overhead limit exceeded",
                "Disk space low", // duplicado
                "New connection error",
                "Authentication failed"
        };

        // Lanzar varias tareas concurrentes que intentan añadir logs
        for (int i = 0; i < 20; i++) {
            final int idx = i % logs.length;
            ex.submit(() -> tsCollector.addLog(logs[idx] + (idx == 6 ? "" : "")));
        }

        ex.shutdown();
        ex.awaitTermination(5, TimeUnit.SECONDS);

        tsCollector.printErrorSummary();
    }
    //Mantener log unicos en orden de ocurrencia
    static class UniqueLogCollector{
        private final LinkedHashSet<String> logs = new LinkedHashSet<>();
        private final int maxLogs;

        public UniqueLogCollector(int maxLogs){
            this.maxLogs = maxLogs;
        }

        /*
        * No es thread-safe: operaciones múltiples (contains + add + remove) no son atómicas.
        * */
        public void addLog(String log){
            if(log == null) return;
            if(logs.contains(log)){
                return;
            }
            if(logs.size() >= maxLogs){
                //Remuevo el log mas antiguo
                String oldest = logs.iterator().next();
                logs.remove(oldest);
            }
            logs.add(log);
        }

        //Get logs in order
        public List<String> getLogInOrder(){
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

    // Versión sencilla thread-safe: sincroniza los métodos críticos.
    // Es útil cuando múltiples hilos pueden invocar add/get/print simultáneamente.
    static class ThreadSafeUniqueLogCollector{
        private final LinkedHashSet<String> logs = new LinkedHashSet<>();
        private final int maxLogs;

        public ThreadSafeUniqueLogCollector(int maxLogs){
            this.maxLogs = maxLogs;
        }

        // Método sincronizado para garantizar atomicidad entre contains/add/remove
        public synchronized void addLog(String log){
            if(log == null) return;
            if(logs.contains(log)){
                return;
            }
            if(logs.size() >= maxLogs){
                String oldest = logs.iterator().next();
                logs.remove(oldest);
            }
            logs.add(log);
        }

        public synchronized List<String> getLogInOrder(){
            return new ArrayList<>(logs);
        }

        public synchronized void printErrorSummary() {
            System.out.println("=== Thread-Safe Unique Error Logs ===");
            int index = 1;
            for (String log : logs) {
                System.out.println(index++ + ". " + log);
            }
        }
    }
}
