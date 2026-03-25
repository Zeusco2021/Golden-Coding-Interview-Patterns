package org.golden;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class HashSetRaceConditionExample {
    public static void main(String[] args) throws InterruptedException {

        // ❌ HashSet NO thread-safe
        Set<Integer> set = new HashSet<>();
        //Set<Integer> set = Collections.synchronizedSet(new HashSet<>());

        // Thread 1
        Thread t1 = new Thread(() -> {
            for (int i = 1; i <= 100; i++) {
                set.add(i);
                sleep(1); // pequeño delay
            }
        });

        // Thread 2
        Thread t2 = new Thread(() -> {
            for (int i = 50; i <= 100; i++) {
                set.add(i);
                sleep(1); // pequeño delay
            }
        });

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        // Resultado final
        System.out.println("Tamaño esperado: 100");
        System.out.println("Tamaño real: " + set.size());

        // Intentar iterar (puede fallar)
        try {
//            synchronized (set) {
//                for (Integer num : set) {
//                    System.out.println(num + " ");
//                }
//            }
            System.out.println("Iteración completada sin error");
        } catch (Exception e) {
            System.out.println("Error durante iteración: " + e);
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

