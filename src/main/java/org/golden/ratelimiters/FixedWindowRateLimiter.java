package org.golden.ratelimiters;

/**
 * RATE LIMITER TIPO 3: FIXED WINDOW
 * Como un reloj con ventanas fijas de tiempo
 */
public class FixedWindowRateLimiter {

    // Tamaño de cada ventana (en milisegundos)
    private final long windowSizeMs;

    // Límite de peticiones por ventana
    private final int limit;

    // Contador de peticiones en la ventana actual
    private int counter;

    // Inicio de la ventana actual
    private long windowStart;

    /**
     * Constructor
     * @param windowSizeSeconds Tamaño de cada ventana en segundos
     * @param limit Peticiones máximas por ventana
     */
    public FixedWindowRateLimiter(int windowSizeSeconds, int limit) {
        this.windowSizeMs = windowSizeSeconds * 1000L;
        this.limit = limit;
        this.counter = 0;
        this.windowStart = System.currentTimeMillis();
    }

    /**
     * ¿Puedo hacer una petición?
     */
    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();

        // ¿Cambiamos de ventana?
        if (now - windowStart >= windowSizeMs) {
            // ¡Nueva ventana! Reiniciamos el contador
            long windowsPassed = (now - windowStart) / windowSizeMs;
            windowStart += windowsPassed * windowSizeMs;
            counter = 0;
            System.out.println("🔄 ¡Nueva ventana! Contador reiniciado");
        }

        // Verificar si estamos dentro del límite
        if (counter < limit) {
            counter++;
            System.out.println("✅ Petición permitida. " +
                    "Ventana actual: " + counter + "/" + limit);
            return true;
        } else {
            System.out.println("❌ ¡Límite alcanzado! " +
                    "Espera a la próxima ventana");
            return false;
        }
    }

    /**
     * EJEMPLO DE USO
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== RATE LIMITER: FIXED WINDOW ===\n");
        System.out.println("Ventanas de 3 segundos, máximo 2 peticiones\n");

        FixedWindowRateLimiter limiter = new FixedWindowRateLimiter(3, 2);

        // Hacer peticiones en ráfaga
        for (int i = 1; i <= 5; i++) {
            System.out.print("Petición " + i + ": ");
            limiter.allowRequest();
            Thread.sleep(500);
        }

        System.out.println("\n⏰ Esperando 3 segundos para nueva ventana...");
        Thread.sleep(3000);

        System.out.println("\n🔄 Probando en nueva ventana:");
        for (int i = 6; i <= 8; i++) {
            System.out.print("Petición " + i + ": ");
            limiter.allowRequest();
            Thread.sleep(500);
        }
    }
}
