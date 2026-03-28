package org.golden.ratelimiters;
import java.util.*;
/**
 * RATE LIMITER TIPO 1: LEAKY BUCKET
 * Como un cubo con agujero - procesa a velocidad constante
 */
public class LeakyBucketRateLimiter {

    // El cubo (cola donde se guardan las peticiones)
    private final Queue<Long> bucket = new LinkedList<>();

    // Capacidad máxima del cubo (cuántos dulces caben)
    private final int capacity;

    // Velocidad de goteo (dulces por segundo)
    private final int leakRate;

    // Último goteo (para saber cuándo limpiar)
    private long lastLeakTime;

    /**
     * Constructor
     * @param capacity Cuántos dulces caben en el cubo
     * @param leakRate Cuántos dulces salen por segundo
     */
    public LeakyBucketRateLimiter(int capacity, int leakRate) {
        this.capacity = capacity;
        this.leakRate = leakRate;
        this.lastLeakTime = System.currentTimeMillis();
    }

    /**
     * ¿Puedo dar un dulce?
     * @return true si se puede, false si está lleno
     */
    public synchronized boolean allowRequest() {
        // PRIMERO: Vaciar el cubo (los dulces que ya se fueron)
        leak();

        // SEGUNDO: ¿Hay espacio en el cubo?
        if (bucket.size() < capacity) {
            // ¡Sí! Agregamos el dulce al cubo
            bucket.add(System.currentTimeMillis());
            System.out.println("🍬 ¡Dulce agregado al cubo! " +
                    "Ahora hay " + bucket.size() + " dulces");
            return true;
        } else {
            // No hay espacio :( El cubo está lleno
            System.out.println("❌ ¡Cubo lleno! No se puede agregar más");
            return false;
        }
    }

    /**
     * Vacía el cubo (los dulces que ya salieron)
     */
    private void leak() {
        long now = System.currentTimeMillis();

        // Calcular cuántos dulces han salido desde el último goteo
        long timePassed = now - lastLeakTime;
        int leaks = (int) (timePassed * leakRate / 1000);

        // Sacar los dulces que ya salieron
        for (int i = 0; i < leaks && !bucket.isEmpty(); i++) {
            bucket.poll();
            System.out.println("💧 ¡Un dulce salió del cubo! Quedan " +
                    bucket.size());
        }

        // Actualizar el tiempo del último goteo
        lastLeakTime = now;
    }

    /**
     * EJEMPLO DE USO
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== RATE LIMITER: LEAKY BUCKET ===\n");

        // Cubo que cabe 5 dulces y gotea 2 por segundo
        LeakyBucketRateLimiter limiter = new LeakyBucketRateLimiter(5, 2);

        // Simular 10 niños queriendo dulces
        for (int i = 1; i <= 10; i++) {
            System.out.print("Niño " + i + ": ");
            boolean puede = limiter.allowRequest();

            if (!puede) {
                System.out.println("😢 Niño " + i + " se va sin dulce");
            }

            Thread.sleep(200); // Esperar 0.2 segundos entre niños
        }

        // Esperar a que el cubo se vacíe
        System.out.println("\n⏰ Esperando 2 segundos...");
        Thread.sleep(2000);

        System.out.println("\n🔄 Probando después de esperar:");
        for (int i = 11; i <= 15; i++) {
            System.out.print("Niño " + i + ": ");
            boolean puede = limiter.allowRequest();
            if (puede) {
                System.out.println("🍬 ¡Sí puede!");
            }
        }
    }
}
