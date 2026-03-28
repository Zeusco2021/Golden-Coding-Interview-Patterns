package org.golden.ratelimiters;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * RATE LIMITER COMPLETO PARA PRODUCCIÓN
 * Combina lo mejor de todos los mundos
 */
public class ProductionRateLimiter {

    // Almacenamiento por usuario/cliente
    private final ConcurrentHashMap<String, UserLimiter> userLimiters = new ConcurrentHashMap<>();

    // Configuración por defecto
    private final int defaultLimit;
    private final int defaultWindowSeconds;
    private final RateLimiterType defaultType;

    public enum RateLimiterType {
        TOKEN_BUCKET,    // Para APIs con ráfagas permitidas
        LEAKY_BUCKET,    // Para procesamiento constante
        FIXED_WINDOW,    // Para límites simples por hora
        SLIDING_WINDOW   // Para límites precisos
    }

    public ProductionRateLimiter(int defaultLimit, int defaultWindowSeconds,
                                 RateLimiterType defaultType) {
        this.defaultLimit = defaultLimit;
        this.defaultWindowSeconds = defaultWindowSeconds;
        this.defaultType = defaultType;
    }

    /**
     * ¿Puede este usuario hacer una petición?
     */
    public boolean allowRequest(String userId) {
        UserLimiter limiter = userLimiters.computeIfAbsent(userId,
                k -> createLimiterForUser(k));

        boolean allowed = limiter.allowRequest();

        if (!allowed) {
            // Registrar para monitoreo
            recordRejection(userId);
        }

        return allowed;
    }

    /**
     * Crea un limiter para un usuario específico
     */
    private UserLimiter createLimiterForUser(String userId) {
        switch (defaultType) {
            case TOKEN_BUCKET:
                return new TokenBucketUserLimiter(defaultLimit, defaultWindowSeconds);
            case LEAKY_BUCKET:
                return new LeakyBucketUserLimiter(defaultLimit, defaultWindowSeconds);
            case FIXED_WINDOW:
                return new FixedWindowUserLimiter(defaultLimit, defaultWindowSeconds);
            case SLIDING_WINDOW:
                return new SlidingWindowUserLimiter(defaultLimit, defaultWindowSeconds);
            default:
                return new TokenBucketUserLimiter(defaultLimit, defaultWindowSeconds);
        }
    }

    private void recordRejection(String userId) {
        // En producción: enviar métricas a CloudWatch, Prometheus, etc.
        System.out.println("📊 [METRICS] Rechazo para usuario: " + userId);
    }

    /**
     * Interfaz para todos los limiters de usuario
     */
    private interface UserLimiter {
        boolean allowRequest();
    }

    /**
     * Implementación con Token Bucket para usuarios
     */
    private static class TokenBucketUserLimiter implements UserLimiter {
        private final AtomicInteger tokens;
        private final int maxTokens;
        private final int refillRate;
        private volatile long lastRefill;

        TokenBucketUserLimiter(int maxTokens, int windowSeconds) {
            this.maxTokens = maxTokens;
            this.refillRate = maxTokens / windowSeconds; // tokens por segundo
            this.tokens = new AtomicInteger(maxTokens);
            this.lastRefill = System.currentTimeMillis();
        }

        @Override
        public boolean allowRequest() {
            refill();
            int current = tokens.get();
            if (current > 0 && tokens.compareAndSet(current, current - 1)) {
                return true;
            }
            return false;
        }

        private void refill() {
            long now = System.currentTimeMillis();
            long timePassed = now - lastRefill;
            int newTokens = (int) (timePassed * refillRate / 1000);

            if (newTokens > 0) {
                int current = tokens.get();
                int updated = Math.min(maxTokens, current + newTokens);
                tokens.compareAndSet(current, updated);
                lastRefill = now;
            }
        }
    }

    /**
     * Implementación con Sliding Window para usuarios
     */
    private static class SlidingWindowUserLimiter implements UserLimiter {
        private final ConcurrentLinkedDeque<Long> timestamps = new ConcurrentLinkedDeque<>();
        private final int limit;
        private final long windowMs;

        SlidingWindowUserLimiter(int limit, int windowSeconds) {
            this.limit = limit;
            this.windowMs = windowSeconds * 1000L;
        }

        @Override
        public boolean allowRequest() {
            long now = System.currentTimeMillis();
            long windowStart = now - windowMs;

            // Limpiar peticiones viejas
            while (!timestamps.isEmpty() && timestamps.peekFirst() < windowStart) {
                timestamps.pollFirst();
            }

            // Verificar límite
            if (timestamps.size() < limit) {
                timestamps.addLast(now);
                return true;
            }

            return false;
        }
    }

    // Implementaciones similares para LeakyBucket y FixedWindow...

    /**
     * EJEMPLO DE USO EN PRODUCCIÓN
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== RATE LIMITER PARA PRODUCCIÓN ===\n");

        // Crear limiter: 5 peticiones por minuto, con Token Bucket
        ProductionRateLimiter limiter = new ProductionRateLimiter(
                5,      // 5 peticiones
                60,     // por minuto
                RateLimiterType.TOKEN_BUCKET
        );

        // Simular 3 usuarios diferentes
        String[] users = {"Juan", "Maria", "Pedro"};

        // Ejecutar en paralelo (muchos usuarios al mismo tiempo)
        ExecutorService executor = Executors.newFixedThreadPool(10);

        for (int i = 0; i < 30; i++) {
            String user = users[i % users.length];
            executor.submit(() -> {
                boolean allowed = limiter.allowRequest(user);
                if (allowed) {
                    System.out.println("✅ " + user + " puede hacer la petición");
                } else {
                    System.out.println("❌ " + user + " ha sido limitado");
                }
            });

            Thread.sleep(200); // Pequeña pausa
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\n🎉 ¡Demostración completada!");
    }
}