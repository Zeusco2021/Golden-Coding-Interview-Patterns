package org.golden;

import java.util.*;

import static java.lang.Thread.sleep;
/*
* Thread-safe means that a class or method can be safely used
by multiple threads concurrently without causing data inconsistency.
* */
public class HashSetThreadSafeExample {

    public static void main(String[] args) throws InterruptedException {

        // HashSet thread-safe
        /* Thread-safe = seguro en concurrencia
        *  No thread-safe = riesgo de corrupción de datos
        */
        Set<Integer> set = Collections.synchronizedSet(new HashSet<>());

        //Set<Integer> set = new HashSet<>();
        // Thread 1
        Thread t1 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                set.add(i);
                System.out.println("Thread 1 agregó: " + i);
                sleep(1000); // ⏳ delay de 2 segundos
            }
        });

        // Thread 2
        Thread t2 = new Thread(() -> {
            for (int i = 3; i <= 10; i++) {
                set.add(i);
                System.out.println("Thread 2 agregó: " + i);
                sleep(500); // ⏳ delay de 2 segundos
            }
        });

        // Iniciar threads
        t1.start();

        // Delay entre hilos (opcional, para ver diferencia)
        Thread.sleep(500);

        t2.start();

        // "Espera a que ese thread termine antes de continuar"
        t1.join();
        t2.join();

        // Mostrar resultado final
        System.out.println("\nContenido final del Set:");
        synchronized (set) {
            for (Integer num : set) {
                System.out.print(num + " ");
            }
        }
    }

    // Método helper para manejar sleep sin try/catch repetido
    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}