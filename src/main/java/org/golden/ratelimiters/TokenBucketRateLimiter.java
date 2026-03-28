package org.golden.ratelimiters;

/**
 * RATE LIMITER TIPO 2: TOKEN BUCKET
 * Como una máquina que da tokens cada cierto tiempo
 */
public class TokenBucketRateLimiter {

    // Tokens disponibles (como monedas para comprar dulces)
    private int tokens;

    // Máximo de tokens que podemos guardar
    private final int maxTokens;

    // Tokens que se generan por segundo
    private final int refillRate;

    // Última vez que generamos tokens
    private long lastRefillTime;

    /**
     * Constructor
     * @param maxTokens Máximo de tokens que podemos tener
     * @param refillRate Tokens generados por segundo
     */
    public TokenBucketRateLimiter(int maxTokens, int refillRate) {
        this.maxTokens = maxTokens;
        this.refillRate = refillRate;
        this.tokens = maxTokens;  // Empezamos con el cubo lleno
        this.lastRefillTime = System.currentTimeMillis();
    }

    /**
     * ¿Puedo comer un dulce?
     * @return true si hay tokens, false si no
     */
    public synchronized boolean allowRequest() {
        // PRIMERO: Generar nuevos tokens (la máquina mágica trabaja)
        refillTokens();

        // SEGUNDO: ¿Hay algún token disponible?
        if (tokens > 0) {
            // ¡Sí! Gastamos un token
            tokens--;
            System.out.println("🍬 ¡Dulce entregado! Te quedan " +
                    tokens + " tokens");
            return true;
        } else {
            // No hay tokens :(
            System.out.println("❌ No tienes tokens para comer dulce");
            return false;
        }
    }

    /**
     * Genera nuevos tokens (la máquina mágica)
     */
    private void refillTokens() {
        long now = System.currentTimeMillis();

        // Calcular cuántos tokens nuevos debemos agregar
        long timePassed = now - lastRefillTime;
        int newTokens = (int) (timePassed * refillRate / 1000);

        if (newTokens > 0) {
            // Agregar tokens, pero sin pasarnos del máximo
            tokens = Math.min(maxTokens, tokens + newTokens);
            System.out.println("🪙 ¡La máquina generó " + newTokens +
                    " tokens! Ahora tienes " + tokens);
            lastRefillTime = now;
        }
    }

    /**
     * EJEMPLO DE USO
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== RATE LIMITER: TOKEN BUCKET ===\n");

        // Máquina que da 3 tokens por segundo, máximo 5 tokens
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(5, 3);

        System.out.println("🎁 ¡Empiezas con 5 tokens!\n");

        // Simular 10 niños queriendo dulces
        for (int i = 1; i <= 10; i++) {
            System.out.print("Niño " + i + ": ");
            boolean puede = limiter.allowRequest();

            if (!puede) {
                System.out.println("😢 Niño " + i + " se va sin dulce");
            }

            Thread.sleep(200); // Esperar 0.2 segundos
        }

        System.out.println("\n⏰ Esperando 1 segundo para que la máquina genere tokens...");
        Thread.sleep(1000);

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
