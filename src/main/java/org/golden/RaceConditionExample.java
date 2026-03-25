package org.golden;

// ❌ EJEMPLO CON PROBLEMA: Contador sin sincronización
public class RaceConditionExample {
    private int counter = 0;

    public void increment() {
        counter++; // No es atómico: leer → incrementar → escribir
    }

    public static void main(String[] args) throws InterruptedException {
        RaceConditionExample example = new RaceConditionExample();

        // 1000 threads incrementan 1000 veces cada uno = esperamos 1,000,000
        Thread[] threads = new Thread[1000];
        for (int i = 0; i < 1000; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    example.increment();
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) t.join();
        System.out.println("Resultado: " + example.counter);
        // Resultado inconsistente: ~950,000 - 999,999 (NUNCA 1,000,000)
    }
}
