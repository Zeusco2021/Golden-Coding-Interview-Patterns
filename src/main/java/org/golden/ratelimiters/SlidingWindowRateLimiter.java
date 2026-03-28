package org.golden.ratelimiters;

import java.util.*;

/**
 * RATE LIMITER TIPO 4: SLIDING WINDOW
 * Como un reloj digital que se desliza segundo a segundo
 */
public class SlidingWindowRateLimiter {

    // Lista de timestamps de peticiones (como una cinta de tiempo)
    private final List<Long> requestTimestamps = new ArrayList<>();

    // Tamaño de la ventana (en segundos)
    private final int windowSizeSeconds;

    // Límite de peticiones en la ventana
    private final int limit;

    /**
     * Constructor
     * @param windowSizeSeconds Tamaño de la ventana en segundos
     * @param limit Peticiones máximas en la ventana
     */
    public SlidingWindowRateLimiter(int windowSizeSeconds, int limit) {
        this.windowSizeSeconds = windowSizeSeconds;
        this.limit = limit;
    }

    /**
     * ¿Puedo hacer una petición?
     */
    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();

        // PRIMERO: Limpiar peticiones viejas (las que salieron de la ventana)
        long windowStart = now - (windowSizeSeconds * 1000L);

        // Quitar todas las peticiones más viejas que la ventana
        requestTimestamps.removeIf(timestamp -> timestamp < windowStart);

        // SEGUNDO: Verificar si podemos agregar una nueva petición
        if (requestTimestamps.size() < limit) {
            // ¡Sí! Agregamos esta petición
            requestTimestamps.add(now);
            System.out.println("✅ Petición permitida. " +
                    "Ahora hay " + requestTimestamps.size() +
                    "/" + limit + " en los últimos " +
                    windowSizeSeconds + " segundos");
            return true;
        } else {
            // No, la ventana está llena
            long oldest = requestTimestamps.get(0);
            long oldestAge = (now - oldest) / 1000;
            System.out.println("❌ Límite alcanzado. " +
                    "Espera " + (windowSizeSeconds - oldestAge) +
                    " segundos para la próxima");
            return false;
        }
    }

    /**
     * Muestra el estado actual de la ventana
     */
    public void printWindowStatus() {
        long now = System.currentTimeMillis();
        long windowStart = now - (windowSizeSeconds * 1000L);

        System.out.println("\n📊 ESTADO DE LA VENTANA:");
        System.out.println("  Ventana: últimos " + windowSizeSeconds + " segundos");
        System.out.println("  Peticiones activas: " + requestTimestamps.size());
        System.out.println("  Límite: " + limit);

        if (!requestTimestamps.isEmpty()) {
            long oldest = requestTimestamps.get(0);
            long oldestAge = (now - oldest) / 1000;
            System.out.println("  Petición más antigua: hace " + oldestAge + " segundos");
        }
    }

    /**
     * EJEMPLO DE USO
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== RATE LIMITER: SLIDING WINDOW ===\n");
        System.out.println("Ventana de 5 segundos, máximo 3 peticiones\n");

        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(5, 3);

        // Hacer peticiones cada segundo
        for (int i = 1; i <= 10; i++) {
            System.out.print("\nPetición " + i + ": ");
            boolean permitida = limiter.allowRequest();
            limiter.printWindowStatus();

            if (!permitida) {
                System.out.println("😢 Petición " + i + " rechazada");
            }

            Thread.sleep(1000);
        }
    }
}
