package org.golden.ratelimiters;

/**
 * Juego para visualizar cómo funciona el Rate Limiter
 */
public class RateLimiterGame {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("🎮 ¡JUEGO DEL RATE LIMITER! 🎮\n");
        System.out.println("Eres el guardián de la máquina de dulces");
        System.out.println("Regla: Cada niño puede comer 2 dulces por minuto\n");

        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(2, 2);

        // Simular un día en la máquina de dulces
        String[] kids = {"👧 Ana", "👦 Luis", "👧 Carla", "👦 Miguel", "👧 Sofía"};

        for (int minute = 1; minute <= 5; minute++) {
            System.out.println("\n⏰ Minuto " + minute + ":");
            System.out.println("─".repeat(40));

            // Cada niño intenta comer cada 15 segundos
            for (String kid : kids) {
                System.out.print(kid + " quiere un dulce... ");
                boolean canEat = limiter.allowRequest();

                if (canEat) {
                    System.out.println("🍬 ¡Toma tu dulce! 😋");
                } else {
                    System.out.println("😢 ¡Espera! Ya comiste 2 dulces este minuto");
                }

                Thread.sleep(3000); // 3 segundos entre niños
            }

            System.out.println("─".repeat(40));
            Thread.sleep(1000);
        }

        System.out.println("\n🏆 ¡Fin del juego! Los niños aprendieron a compartir");
    }
}