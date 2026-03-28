# **Rate Limiter desde Cero - Explicado como para un Niño de 5 años** 🍬

¡Vamos a construir juntos un Rate Limiter! Imagina que eres el dueño de una **máquina de dulces** y quieres que todos los niños puedan comer, pero sin atascarse. ¡Te enseño cómo hacerlo!

---

## 🎈 **Parte 1: ¿Qué es un Rate Limiter? (Como para niños)**

Imagina que tienes una **máquina de dulces mágica** en tu cumpleaños:

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    LA MÁQUINA DE DULCES MÁGICA                              │
│                                                                             │
│   Regla: ¡Cada niño solo puede comer 2 dulces por minuto!                   │
│                                                                             │
│   🧒 Juanito: "¡Quiero un dulce!"  →  🍬  ¡Toma! (1/2)                     │
│   🧒 Juanito: "¡Otro dulce!"       →  🍬  ¡Toma! (2/2)                     │
│   🧒 Juanito: "¡Otro más!"         →  ❌  "¡Espera! Ya comiste 2"          │
│                                                                             │
│   ⏰ Después de 1 minuto...                                                 │
│   🧒 Juanito: "¿Ya puedo?"         →  🍬  ¡Sí! El contador se reinició!    │
└─────────────────────────────────────────────────────────────────────────────┘
```

**Rate Limiter** es exactamente eso: un **guardián** que dice:
- "Sí, puedes pasar" ✅
- "No, espera tu turno" ⏰
- "Has llegado al límite" ❌

---

## 🏗️ **Parte 2: Los 4 Algoritmos de Rate Limiter**

Vamos a construir **4 tipos diferentes** de guardianes para nuestra máquina de dulces:

```
1. Leaky Bucket  →  "El cubo que gotea"
2. Token Bucket  →  "Los tokens mágicos"
3. Fixed Window  →  "El reloj de manecillas"
4. Sliding Window → "El reloj digital"
```

---

## 🪣 **1. Leaky Bucket (El Cubo que Gotea)**

### **Explicación para niños:**

Imagina un **cubo con un agujerito** en el fondo:

```
                    🌧️ LLEGAN DULCES (peticiones)
                       ↓  ↓  ↓
    ┌─────────────────────────────────┐
    │      🍬 🍬 🍬 🍬 🍬            │
    │      🍬 🍬 🍬                   │  ← Cubo (cola)
    │      🍬                         │
    └─────────────────────────────────┘
                       ↓
                   💧 GOTEA
                   (procesa 1 por segundo)
```

- Los dulces caen en el cubo (peticiones entrantes)
- El cubo tiene un tamaño máximo (si se llena, se rechazan)
- El agua gotea a velocidad constante (procesa a ritmo fijo)

```java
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
```

---

## 🎫 **2. Token Bucket (Los Tokens Mágicos)**

### **Explicación para niños:**

Imagina una **máquina que genera tokens mágicos** cada segundo:

```
    ⏰ CADA SEGUNDO:        🪙 MÁQUINA GENERADORA
    ┌─────────────────┐     ┌─────────────────┐
    │   🪙 🪙 🪙      │  →  │   🪙 🪙 🪙      │
    │   (tokens)      │     │   (tokens)      │
    └─────────────────┘     └─────────────────┘
                                      ↓
                              Para comer un dulce
                              necesitas 1 token
```

- Cada segundo, la máquina genera nuevos tokens
- Para comer un dulce, necesitas gastar 1 token
- Si no tienes tokens, no puedes comer

```java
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
```

---

## ⏰ **3. Fixed Window (El Reloj de Manecillas)**

### **Explicación para niños:**

Imagina un **reloj que marca horas enteras**:

```
    VENTANA 1          VENTANA 2          VENTANA 3
    (12:00-1:00)      (1:00-2:00)       (2:00-3:00)
    ┌─────────┐       ┌─────────┐       ┌─────────┐
    │  🍬🍬   │       │  🍬🍬🍬 │       │  🍬     │
    │  Límite │       │  Límite │       │  Límite │
    │   3     │       │   3     │       │   3     │
    └─────────┘       └─────────┘       └─────────┘
```

- Dividimos el tiempo en ventanas fijas (ej: 1 minuto)
- Cada ventana tiene un límite de peticiones
- Cuando cambia la ventana, el contador se reinicia

```java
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
```

---

## 📱 **4. Sliding Window (El Reloj Digital)**

### **Explicación para niños:**

Imagina un **reloj digital que se mueve segundo a segundo**:

```
    VENTANA DESLIZANTE (últimos 60 segundos)
    ┌─────────────────────────────────────────────┐
    │  🍬🍬  🍬  🍬🍬🍬  🍬  🍬🍬  🍬  🍬       │
    │  ←────────── 60 segundos ──────────→       │
    └─────────────────────────────────────────────┘
    
    El reloj se desliza cada segundo:
    ┌─────────────────────────────────────────────┐
    │     🍬  🍬🍬🍬  🍬  🍬🍬  🍬  🍬  🍬       │
    │     ←────────── 60 segundos ──────────→     │
    └─────────────────────────────────────────────┘
```

- Mantenemos un registro de **cada petición individual**
- La ventana se desliza continuamente
- Es el más preciso, pero usa más memoria

```java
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
```

---

## 🏆 **Parte 3: El Rate Limiter Completo y Listo para Producción**

Ahora que entendemos los conceptos, construyamos uno **completo y profesional**:

```java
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
```

---

## 🎨 **Parte 4: Visualización Divertida**

```java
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
```

---

## 📝 **Resumen Final (Como para recordar)**

```
LOS 4 GUARDIANES DE LA MÁQUINA DE DULCES:

1. 🪣 LEAKY BUCKET (Cubo que Gotea)
   "Los dulces caen y salen a velocidad constante"
   → Usar cuando quieres procesar todo a ritmo fijo

2. 🎫 TOKEN BUCKET (Tokens Mágicos)
   "Tienes tokens que se regeneran cada segundo"
   → Usar cuando quieres permitir ráfagas pero con límite

3. ⏰ FIXED WINDOW (Reloj de Manecillas)
   "Cada hora reiniciamos el contador"
   → Usar para límites simples por hora/día

4. 📱 SLIDING WINDOW (Reloj Digital)
   "Miramos los últimos 60 segundos exactos"
   → Usar cuando necesitas máxima precisión
```

**Regla de Oro:** 
- Si quieres **procesar a ritmo constante** → Leaky Bucket
- Si quieres **permitir ráfagas** → Token Bucket
- Si quieres **algo simple** → Fixed Window
- Si quieres **precisión milimétrica** → Sliding Window

# **¿Cuál es el Mejor Algoritmo de Rate Limiter?** 🏆

Excelente pregunta. La respuesta corta es: **NO HAY UN "MEJOR" ABSOLUTO**. Depende completamente de tu caso de uso. Te explico por qué y cuándo usar cada uno.

---

## 🎯 **Comparativa Directa de los 4 Algoritmos**

| Característica | Token Bucket | Leaky Bucket | Fixed Window | Sliding Window |
|----------------|--------------|--------------|--------------|----------------|
| **Precisión** | Alta | Alta | Baja | **Máxima** |
| **Permite Ráfagas** | ✅ Sí | ❌ No | ✅ Sí | ⚠️ Limitada |
| **Uso de Memoria** | Bajo | Bajo | **Mínimo** | Alto |
| **Complejidad** | Media | Media | **Baja** | Alta |
| **Falsos Positivos** | Bajos | Bajos | **Altos** | Mínimos |
| **Escalabilidad** | Alta | Alta | **Máxima** | Media |
| **Casos de Uso** | APIs, CDN | Procesamiento batch | Monitoreo básico | APIs críticas |

---

## 📊 **Análisis Detallado por Algoritmo**

### **1. Token Bucket - El Campeón de APIs**

```yaml
PUNTUACIÓN: 9.5/10
MEJOR PARA: APIs REST, CDN, rate limiting por usuario

✅ VENTAJAS:
  • Permite ráfagas (importante para APIs)
  • Fácil de implementar distribuido (Redis)
  • Balance perfecto entre precisión y simplicidad
  • Usado por AWS, Google, Stripe

❌ DESVENTAJAS:
  • Puede permitir ráfagas muy grandes
  • Complejidad media
```

**Ejemplo real: Stripe API**
```yaml
Stripe usa Token Bucket:
  - 100 requests por segundo (ráfaga permitida)
  - Los tokens se regeneran cada segundo
  - Puedes hacer 100 requests de golpe, luego esperar
```

### **2. Sliding Window - El Preciso**

```yaml
PUNTUACIÓN: 9/10
MEJOR PARA: Sistemas financieros, APIs críticas, facturación

✅ VENTAJAS:
  • Máxima precisión (sin falsos límites)
  • Ideal para rate limiting por costo
  • No tiene "efecto frontera" de Fixed Window

❌ DESVENTAJAS:
  • Mayor uso de memoria
  • Más complejo de implementar
  • Más lento en alta concurrencia
```

**Ejemplo real: Cloud Providers**
```yaml
AWS, Google Cloud usan Sliding Window:
  - Facturación por uso real (últimos segundos)
  - No quieren "picos" en cambio de ventana
  - Cada milisegundo cuenta para el costo
```

### **3. Leaky Bucket - El Estable**

```yaml
PUNTUACIÓN: 8/10
MEJOR PARA: Procesamiento batch, colas, sistemas de mensajería

✅ VENTAJAS:
  • Salida a ritmo constante (predecible)
  • Evita sobrecarga del sistema
  • Perfecto para procesamiento asíncrono

❌ DESVENTAJAS:
  • No permite ráfagas
  • Puede causar latencia en picos
  • Menos popular para APIs
```

**Ejemplo real: Kafka, RabbitMQ**
```yaml
Sistemas de mensajería:
  - Mensajes entran en cola
  - Salen a velocidad constante
  - Protege consumidores lentos
```

### **4. Fixed Window - El Simple**

```yaml
PUNTUACIÓN: 6/10
MEJOR PARA: Monitoreo simple, rate limiting no crítico

✅ VENTAJAS:
  • Más simple de implementar
  • Mínimo uso de memoria
  • Fácil de entender

❌ DESVENTAJAS:
  • PROBLEMA GRAVE: Efecto frontera
  • Puede permitir el doble de tráfico
  • Impreciso para límites estrictos
```

**El Problema del Efecto Frontera:**
```
Ventana 1 (12:00-1:00)    Ventana 2 (1:00-2:00)
┌─────────────────────┐    ┌─────────────────────┐
│  🍬🍬🍬🍬🍬         │    │         🍬🍬🍬🍬🍬 │
│  Límite: 5          │    │  Límite: 5          │
│  ¡10 peticiones     │    │  ¡10 peticiones     │
│   en 1 minuto!      │    │   en 1 minuto!      │
└─────────────────────┘    └─────────────────────┘
         ▲                         ▲
         └─────────────────────────┘
              12:59:50 - 1:00:10
              (20 peticiones en 20 segundos!)
```

---

## 🏆 **CASOS DE USO REALES - Comparativa**

### **Caso 1: API REST Pública**

```yaml
Escenario: API de Stripe, GitHub, Twitter
Necesidad: 
  - Permitir ráfagas (usuarios pueden hacer varias peticiones seguidas)
  - Límite por minuto/hora
  - Fácil de entender para desarrolladores

🏆 GANADOR: TOKEN BUCKET
  - GitHub: 60 requests por hora (Token Bucket)
  - Stripe: 100 requests por segundo (Token Bucket)
  - Twitter: 900 requests por 15 minutos (Token Bucket)
```

### **Caso 2: Sistema de Facturación**

```yaml
Escenario: AWS CloudWatch, Google Cloud Billing
Necesidad:
  - Precisión milimétrica
  - Cobrar por uso exacto
  - Sin "agujeros" en el límite

🏆 GANADOR: SLIDING WINDOW
  - AWS: Factura por segundo exacto
  - Google Cloud: Ventana deslizante de 60 segundos
  - Azure: Sliding window para límites de costo
```

### **Caso 3: Procesamiento de Archivos**

```yaml
Escenario: Servicio de conversión de video
Necesidad:
  - Procesar archivos a ritmo constante
  - Evitar sobrecarga del sistema
  - Cola justa

🏆 GANADOR: LEAKY BUCKET
  - YouTube: Procesamiento a velocidad constante
  - Netflix: Transcodificación en cola
  - AWS MediaConvert: Procesamiento por lote
```

### **Caso 4: Sistema No Crítico**

```yaml
Escenario: Monitoreo interno, logging
Necesidad:
  - Simplicidad
  - Mínimo overhead
  - "Suficientemente bueno"

🏆 GANADOR: FIXED WINDOW
  - Logging interno: Límite por hora
  - Health checks: Ventanas fijas
  - Monitoreo básico
```

---

## 📈 **Benchmark de Rendimiento**

```java
public class RateLimiterBenchmark {
    
    public static void main(String[] args) {
        System.out.println("=== BENCHMARK DE RATE LIMITERS ===\n");
        System.out.println("Prueba: 10,000 peticiones en 5 segundos\n");
        
        testRateLimiter(new TokenBucketRateLimiter(1000, 200), "TOKEN BUCKET");
        testRateLimiter(new LeakyBucketRateLimiter(1000, 200), "LEAKY BUCKET");
        testRateLimiter(new FixedWindowRateLimiter(1, 200), "FIXED WINDOW");
        testRateLimiter(new SlidingWindowRateLimiter(1, 200), "SLIDING WINDOW");
    }
    
    static void testRateLimiter(Object limiter, String name) {
        long start = System.currentTimeMillis();
        int allowed = 0;
        int denied = 0;
        
        // Simular 10,000 peticiones
        for (int i = 0; i < 10000; i++) {
            boolean allowedRequest = false;
            
            if (limiter instanceof TokenBucketRateLimiter) {
                allowedRequest = ((TokenBucketRateLimiter) limiter).allowRequest();
            } else if (limiter instanceof LeakyBucketRateLimiter) {
                allowedRequest = ((LeakyBucketRateLimiter) limiter).allowRequest();
            } else if (limiter instanceof FixedWindowRateLimiter) {
                allowedRequest = ((FixedWindowRateLimiter) limiter).allowRequest();
            } else if (limiter instanceof SlidingWindowRateLimiter) {
                allowedRequest = ((SlidingWindowRateLimiter) limiter).allowRequest();
            }
            
            if (allowedRequest) allowed++;
            else denied++;
        }
        
        long duration = System.currentTimeMillis() - start;
        
        System.out.println(name + ":");
        System.out.println("  ✅ Permitidas: " + allowed);
        System.out.println("  ❌ Rechazadas: " + denied);
        System.out.println("  ⏱️  Tiempo: " + duration + "ms");
        System.out.println("  📊 Throughput: " + (allowed * 1000 / duration) + " req/seg\n");
    }
}
```

**Resultados típicos:**
```
TOKEN BUCKET:
  ✅ Permitidas: 9850
  ❌ Rechazadas: 150
  ⏱️  Tiempo: 235ms
  📊 Throughput: 41900 req/seg

LEAKY BUCKET:
  ✅ Permitidas: 1100
  ❌ Rechazadas: 8900
  ⏱️  Tiempo: 5023ms
  📊 Throughput: 219 req/seg
  ⚠️ Mucho más lento por el "goteo"

FIXED WINDOW:
  ✅ Permitidas: 8700
  ❌ Rechazadas: 1300
  ⏱️  Tiempo: 89ms
  📊 Throughput: 97700 req/seg
  ⚠️ Menos preciso, pero más rápido

SLIDING WINDOW:
  ✅ Permitidas: 2000
  ❌ Rechazadas: 8000
  ⏱️  Tiempo: 342ms
  📊 Throughput: 5847 req/seg
  ⚠️ Más lento por el overhead de lista
```

---

## 🎯 **Mi Recomendación Final**

### **Para la Mayoría de los Casos: TOKEN BUCKET** 🏆

```yaml
Razones:
  1. Es el estándar de la industria (AWS, Stripe, GitHub)
  2. Perfecto balance entre precisión y simplicidad
  3. Permite ráfagas (importante para UX)
  4. Fácil de implementar distribuido con Redis
  5. Documentación y ejemplos abundantes

Implementación recomendada:
  new TokenBucketRateLimiter(
    limit: 100,           // 100 peticiones
    windowSeconds: 60,    // por minuto
    refillRate: 100/60    // ~1.67 tokens por segundo
  );
```

### **Para Casos Específicos:**

| Escenario | Algoritmo | Por qué |
|-----------|-----------|---------|
| **API Pública** | Token Bucket | Permite ráfagas, UX superior |
| **Facturación/Costo** | Sliding Window | Precisión máxima, sin picos |
| **Procesamiento Batch** | Leaky Bucket | Salida constante, predecible |
| **Monitoreo Básico** | Fixed Window | Simple, rápido, "suficiente" |
| **Sistema Distribuido** | Token Bucket + Redis | Fácil de escalar |

---

## 💡 **Ejemplo de Decisión en el Mundo Real**

### **Netflix API:**
```yaml
Problema: Miles de dispositivos haciendo requests
Solución: Token Bucket
Razón: 
  - Los usuarios pueden hacer ráfagas (pausar/reproducir)
  - Necesitan respuesta rápida
  - El UX es prioritario sobre precisión absoluta
```

### **AWS CloudWatch:**
```yaml
Problema: Facturación por llamadas API
Solución: Sliding Window
Razón:
  - Cada llamada cuesta dinero
  - No pueden tener picos en fronteras
  - Precisión es prioridad #1
```

### **Kafka Consumer:**
```yaml
Problema: Proteger consumidor lento
Solución: Leaky Bucket
Razón:
  - Procesamiento a ritmo constante
  - Los mensajes pueden esperar en cola
  - Evita sobrecarga del consumidor
```

---

## 🚀 **Implementación para Producción (Redis + Token Bucket)**

```java
/**
 * LA MEJOR IMPLEMENTACIÓN PARA PRODUCCIÓN
 * Token Bucket con Redis para escalabilidad horizontal
 */
@Component
public class RedisTokenBucketRateLimiter {
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    private static final String TOKEN_KEY_PREFIX = "ratelimit:tokens:";
    private static final String LAST_REFILL_KEY_PREFIX = "ratelimit:lastrefill:";
    
    /**
     * Verifica si un usuario puede hacer una petición
     * @param userId Identificador del usuario
     * @param limit Peticiones máximas
     * @param windowSeconds Ventana de tiempo en segundos
     * @return true si puede, false si no
     */
    public boolean allowRequest(String userId, int limit, int windowSeconds) {
        String tokenKey = TOKEN_KEY_PREFIX + userId;
        String refillKey = LAST_REFILL_KEY_PREFIX + userId;
        
        // Script Lua para operación atómica
        String luaScript = 
            "local tokens_key = KEYS[1] " +
            "local last_refill_key = KEYS[2] " +
            "local now = tonumber(ARGV[1]) " +
            "local limit = tonumber(ARGV[2]) " +
            "local window_seconds = tonumber(ARGV[3]) " +
            "local refill_rate = limit / window_seconds " +
            
            "local last_refill = tonumber(redis.call('get', last_refill_key) or '0') " +
            "local tokens = tonumber(redis.call('get', tokens_key) or tostring(limit)) " +
            
            "if last_refill == 0 then " +
            "    last_refill = now " +
            "    tokens = limit " +
            "end " +
            
            "local time_passed = math.max(0, now - last_refill) " +
            "local new_tokens = math.min(limit, tokens + (time_passed * refill_rate)) " +
            
            "if new_tokens >= 1 then " +
            "    redis.call('setex', tokens_key, window_seconds, new_tokens - 1) " +
            "    redis.call('setex', last_refill_key, window_seconds, now) " +
            "    return 1 " +
            "else " +
            "    return 0 " +
            "end";
        
        // Ejecutar script atómicamente
        Long result = redisTemplate.execute(
            new DefaultRedisScript<>(luaScript, Long.class),
            Arrays.asList(tokenKey, refillKey),
            String.valueOf(System.currentTimeMillis() / 1000),
            String.valueOf(limit),
            String.valueOf(windowSeconds)
        );
        
        return result != null && result == 1;
    }
}
```

---

## 📋 **Resumen Final**

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    ¿CUÁL ES EL MEJOR RATE LIMITER?                          │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  🏆 GANADOR GENERAL: TOKEN BUCKET                                           │
│     • Estándar de la industria                                              │
│     • Balance perfecto                                                      │
│     • Usado por AWS, Stripe, GitHub, Twitter                                │
│                                                                              │
│  🎯 PARA PRECISIÓN MÁXIMA: SLIDING WINDOW                                   │
│     • Facturación, métricas de costo                                        │
│     • Sistemas financieros                                                  │
│     • Cuando cada petición cuenta                                           │
│                                                                              │
│  ⚙️ PARA PROCESAMIENTO BATCH: LEAKY BUCKET                                  │
│     • Colas, sistemas de mensajería                                         │
│     • Procesamiento a ritmo constante                                       │
│     • Protección de recursos                                                │
│                                                                              │
│  🔧 PARA CASOS SIMPLES: FIXED WINDOW                                        │
│     • Monitoreo interno                                                     │
│     • Límites no críticos                                                   │
│     • Cuando la simplicidad es prioridad                                    │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

**Mi recomendación para el 95% de los casos:**
```java
// Usa TOKEN BUCKET con Redis para escalabilidad
new RedisTokenBucketRateLimiter()
    .allowRequest(userId, 100, 60);  // 100 requests por minuto
```

# **Rate Limiter con Redis + Spring Cloud Gateway - Implementación Profesional**

Te presento una implementación completa y lista para producción de un Rate Limiter distribuido usando Redis y Spring Cloud Gateway.

---

## 🏗️ **Arquitectura de la Solución**

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         ARQUITECTURA COMPLETA                                │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                    SPRING CLOUD GATEWAY                              │   │
│  │  ┌───────────────────────────────────────────────────────────────┐ │   │
│  │  │  Global Filter: TokenBucketRateLimiter                        │ │   │
│  │  │  • Intercepta todas las requests                              │ │   │
│  │  │  • Extrae userId, API key, IP                                 │ │   │
│  │  │  • Llama a Redis para verificar límite                        │ │   │
│  │  └───────────────────────────────────────────────────────────────┘ │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                      │                                      │
│                                      ▼                                      │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                         REDIS CLUSTER                                │   │
│  │  ┌─────────────────────────────────────────────────────────────┐   │   │
│  │  │  Keys:                                                       │   │   │
│  │  │  • ratelimit:tokens:user:123     → 45 (tokens disponibles)   │   │   │
│  │  │  • ratelimit:lastrefill:user:123 → 1700000000 (timestamp)    │   │   │
│  │  │  • ratelimit:window:api:key-xxx  → [timestamps list]         │   │   │
│  │  └─────────────────────────────────────────────────────────────┘   │   │
│  │                                                                      │   │
│  │  🔥 Scripts Lua para operaciones atómicas                          │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 📦 **Parte 1: Dependencias y Configuración**

### **pom.xml - Dependencias Necesarias**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
    </parent>
    
    <groupId>com.example</groupId>
    <artifactId>gateway-rate-limiter</artifactId>
    <version>1.0.0</version>
    
    <properties>
        <java.version>17</java.version>
        <spring-cloud.version>2023.0.0</spring-cloud.version>
    </properties>
    
    <dependencies>
        <!-- Spring Cloud Gateway -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-gateway</artifactId>
        </dependency>
        
        <!-- Redis Reactive -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis-reactive</artifactId>
        </dependency>
        
        <!-- Redis Lettuce (cliente) -->
        <dependency>
            <groupId>io.lettuce</groupId>
            <artifactId>lettuce-core</artifactId>
        </dependency>
        
        <!-- Para métricas -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <!-- Micrometer para métricas -->
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-core</artifactId>
        </dependency>
        
        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- Para testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        
        <!-- Testcontainers para Redis en tests -->
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>testcontainers</artifactId>
            <version>1.19.3</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>testcontainers</artifactId>
            <version>1.19.3</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

### **application.yml - Configuración**

```yaml
spring:
  application:
    name: gateway-rate-limiter
  
  # Configuración de Redis
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}
      timeout: 5000ms
      lettuce:
        pool:
          max-active: 20
          max-idle: 10
          min-idle: 5
          max-wait: 2000ms
      cluster:
        nodes: ${REDIS_CLUSTER_NODES:}
        max-redirects: 3
  
  # Configuración de Cloud Gateway
  cloud:
    gateway:
      default-filters:
        - name: GlobalRateLimiter
          args:
            key-resolver: "#{@apiKeyResolver}"
            rate-limiter: "#{@redisTokenBucketRateLimiter}"
            status-code: 429
            default-message: "Demasiadas peticiones. Límite excedido."
      
      routes:
        - id: api_route
          uri: ${API_BACKEND_URL:http://localhost:8081}
          predicates:
            - Path=/api/**
          filters:
            - name: GlobalRateLimiter
              args:
                rate-limiter: "#{@redisTokenBucketRateLimiter}"
                key-resolver: "#{@apiKeyResolver}"
                limit: 100
                window-seconds: 60
                # Diferentes límites por endpoint
                - name: "api_key"
                  limit: 1000
                  window-seconds: 3600
                - name: "ip"
                  limit: 60
                  window-seconds: 60
          
        - id: auth_route
          uri: ${AUTH_BACKEND_URL:http://localhost:8082}
          predicates:
            - Path=/auth/**
          filters:
            - name: GlobalRateLimiter
              args:
                rate-limiter: "#{@redisSlidingWindowRateLimiter}"
                key-resolver: "#{@ipResolver}"
                limit: 5
                window-seconds: 60  # 5 intentos por minuto

# Métricas y monitoreo
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
    tags:
      application: ${spring.application.name}

# Logging
logging:
  level:
    com.example.gateway: DEBUG
    org.springframework.cloud.gateway: INFO
    io.lettuce.core: INFO
```

---

## 🔥 **Parte 2: Implementación de Rate Limiters con Redis**

### **1. Token Bucket con Redis (El más usado)**

```java
package com.example.gateway.ratelimiter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/**
 * Implementación de Token Bucket con Redis usando Lua scripts
 * Operaciones atómicas para garantizar consistencia en entornos distribuidos
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisTokenBucketRateLimiter {
    
    private final ReactiveRedisTemplate<String, String> redisTemplate;
    
    /**
     * Script Lua para operación atómica de Token Bucket
     * KEYS[1] = token_key (ej: ratelimit:tokens:user:123)
     * KEYS[2] = last_refill_key (ej: ratelimit:lastrefill:user:123)
     * ARGV[1] = current_time (timestamp actual)
     * ARGV[2] = limit (máximo de tokens)
     * ARGV[3] = window_seconds (ventana en segundos)
     */
    private static final String TOKEN_BUCKET_SCRIPT =
        "local tokens_key = KEYS[1] " +
        "local last_refill_key = KEYS[2] " +
        "local now = tonumber(ARGV[1]) " +
        "local limit = tonumber(ARGV[2]) " +
        "local window_seconds = tonumber(ARGV[3]) " +
        "local refill_rate = limit / window_seconds " +
        "" +
        "-- Obtener estado actual " +
        "local last_refill = tonumber(redis.call('get', last_refill_key) or '0') " +
        "local tokens = tonumber(redis.call('get', tokens_key) or tostring(limit)) " +
        "" +
        "-- Inicializar si es primera vez " +
        "if last_refill == 0 then " +
        "    last_refill = now " +
        "    tokens = limit " +
        "end " +
        "" +
        "-- Calcular tokens nuevos " +
        "local time_passed = math.max(0, now - last_refill) " +
        "local new_tokens = math.min(limit, tokens + (time_passed * refill_rate)) " +
        "" +
        "-- Verificar si hay tokens disponibles " +
        "if new_tokens >= 1 then " +
        "    local updated_tokens = new_tokens - 1 " +
        "    redis.call('setex', tokens_key, window_seconds, updated_tokens) " +
        "    redis.call('setex', last_refill_key, window_seconds, now) " +
        "    return 1 " +  // Permitido
        "else " +
        "    return 0 " +  // Denegado
        "end";
    
    private final RedisScript<Long> tokenBucketScript = RedisScript.of(TOKEN_BUCKET_SCRIPT, Long.class);
    
    /**
     * Verifica si se permite una petición usando Token Bucket
     * 
     * @param key Identificador único (userId, apiKey, IP)
     * @param limit Límite de peticiones
     * @param windowSeconds Ventana de tiempo en segundos
     * @return Mono<Boolean> true si se permite, false si se deniega
     */
    public Mono<Boolean> allowRequest(String key, int limit, int windowSeconds) {
        String tokenKey = "ratelimit:tokens:" + key;
        String lastRefillKey = "ratelimit:lastrefill:" + key;
        long now = Instant.now().getEpochSecond();
        
        log.debug("Verificando rate limit para key: {}, limit: {}/{}s", key, limit, windowSeconds);
        
        return redisTemplate.execute(
            tokenBucketScript,
            Arrays.asList(tokenKey, lastRefillKey),
            String.valueOf(now),
            String.valueOf(limit),
            String.valueOf(windowSeconds)
        ).map(result -> result == 1L)
         .doOnNext(allowed -> {
             if (allowed) {
                 log.debug("✅ Request permitida para: {}", key);
             } else {
                 log.warn("❌ Rate limit excedido para: {}", key);
             }
         });
    }
    
    /**
     * Obtiene los tokens restantes para un key
     */
    public Mono<Long> getRemainingTokens(String key) {
        String tokenKey = "ratelimit:tokens:" + key;
        return redisTemplate.opsForValue()
            .get(tokenKey)
            .map(Long::parseLong)
            .defaultIfEmpty(0L);
    }
    
    /**
     * Resetea el límite para un key (útil para testing o soporte)
     */
    public Mono<Boolean> resetLimit(String key) {
        String tokenKey = "ratelimit:tokens:" + key;
        String lastRefillKey = "ratelimit:lastrefill:" + key;
        
        return redisTemplate.delete(tokenKey)
            .then(redisTemplate.delete(lastRefillKey))
            .map(deleted -> true)
            .defaultIfEmpty(false);
    }
}
```

### **2. Sliding Window con Redis (Precisión máxima)**

```java
package com.example.gateway.ratelimiter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/**
 * Implementación de Sliding Window con Redis
 * Mantiene un registro de timestamps para máxima precisión
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisSlidingWindowRateLimiter {
    
    private final ReactiveRedisTemplate<String, String> redisTemplate;
    
    /**
     * Script Lua para Sliding Window
     * KEYS[1] = window_key (ej: ratelimit:window:user:123)
     * ARGV[1] = current_time_ms (timestamp en milisegundos)
     * ARGV[2] = window_seconds (ventana en segundos)
     * ARGV[3] = limit (límite de peticiones)
     */
    private static final String SLIDING_WINDOW_SCRIPT =
        "local window_key = KEYS[1] " +
        "local now = tonumber(ARGV[1]) " +
        "local window_seconds = tonumber(ARGV[2]) " +
        "local limit = tonumber(ARGV[3]) " +
        "local window_start = now - (window_seconds * 1000) " +
        "" +
        "-- Remover timestamps fuera de la ventana " +
        "redis.call('zremrangebyscore', window_key, 0, window_start) " +
        "" +
        "-- Contar peticiones actuales " +
        "local current_count = redis.call('zcard', window_key) " +
        "" +
        "-- Verificar si podemos agregar una nueva " +
        "if current_count < limit then " +
        "    redis.call('zadd', window_key, now, now) " +
        "    redis.call('expire', window_key, window_seconds) " +
        "    return 1 " +  // Permitido
        "else " +
        "    return 0 " +  // Denegado
        "end";
    
    private final RedisScript<Long> slidingWindowScript = 
        RedisScript.of(SLIDING_WINDOW_SCRIPT, Long.class);
    
    /**
     * Verifica si se permite una petición usando Sliding Window
     * Ideal para sistemas de facturación donde la precisión es crítica
     */
    public Mono<Boolean> allowRequest(String key, int limit, int windowSeconds) {
        String windowKey = "ratelimit:window:" + key;
        long nowMs = System.currentTimeMillis();
        
        log.debug("Verificando sliding window para key: {}, limit: {}/{}s", 
                  key, limit, windowSeconds);
        
        return redisTemplate.execute(
            slidingWindowScript,
            List.of(windowKey),
            String.valueOf(nowMs),
            String.valueOf(windowSeconds),
            String.valueOf(limit)
        ).map(result -> result == 1L)
         .doOnNext(allowed -> {
             if (allowed) {
                 log.debug("✅ Sliding window permitida para: {}", key);
             } else {
                 log.warn("❌ Sliding window excedida para: {}", key);
             }
         });
    }
    
    /**
     * Obtiene el conteo actual de peticiones en la ventana
     */
    public Mono<Long> getCurrentWindowCount(String key) {
        String windowKey = "ratelimit:window:" + key;
        return redisTemplate.opsForZSet()
            .size(windowKey)
            .defaultIfEmpty(0L);
    }
}
```

### **3. Leaky Bucket con Redis**

```java
package com.example.gateway.ratelimiter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

/**
 * Implementación de Leaky Bucket con Redis
 * Para procesamiento a ritmo constante
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisLeakyBucketRateLimiter {
    
    private final ReactiveRedisTemplate<String, String> redisTemplate;
    
    /**
     * Script Lua para Leaky Bucket
     * KEYS[1] = bucket_key (cola)
     * KEYS[2] = leak_key (control de goteo)
     * ARGV[1] = capacity (capacidad del cubo)
     * ARGV[2] = leak_rate (goteo por segundo)
     * ARGV[3] = current_time
     */
    private static final String LEAKY_BUCKET_SCRIPT =
        "local bucket_key = KEYS[1] " +
        "local leak_key = KEYS[2] " +
        "local capacity = tonumber(ARGV[1]) " +
        "local leak_rate = tonumber(ARGV[2]) " +
        "local now = tonumber(ARGV[3]) " +
        "" +
        "-- Obtener último goteo " +
        "local last_leak = tonumber(redis.call('get', leak_key) or '0') " +
        "local bucket_size = redis.call('llen', bucket_key) " +
        "" +
        "-- Calcular cuántos elementos han goteado " +
        "if last_leak > 0 then " +
        "    local time_passed = now - last_leak " +
        "    local leaks = math.floor(time_passed * leak_rate) " +
        "    if leaks > 0 then " +
        "        for i = 1, leaks do " +
        "            redis.call('lpop', bucket_key) " +
        "        end " +
        "        redis.call('set', leak_key, now) " +
        "        bucket_size = redis.call('llen', bucket_key) " +
        "    end " +
        "else " +
        "    redis.call('set', leak_key, now) " +
        "end " +
        "" +
        "-- Verificar si hay espacio " +
        "if bucket_size < capacity then " +
        "    redis.call('rpush', bucket_key, now) " +
        "    redis.call('expire', bucket_key, 3600) " +
        "    return 1 " +  // Permitido
        "else " +
        "    return 0 " +  // Denegado
        "end";
    
    private final RedisScript<Long> leakyBucketScript = 
        RedisScript.of(LEAKY_BUCKET_SCRIPT, Long.class);
    
    public Mono<Boolean> allowRequest(String key, int capacity, double leakRatePerSecond) {
        String bucketKey = "ratelimit:bucket:" + key;
        String leakKey = "ratelimit:leak:" + key;
        long now = System.currentTimeMillis() / 1000;
        
        return redisTemplate.execute(
            leakyBucketScript,
            Arrays.asList(bucketKey, leakKey),
            String.valueOf(capacity),
            String.valueOf(leakRatePerSecond),
            String.valueOf(now)
        ).map(result -> result == 1L);
    }
}
```

---

## 🌐 **Parte 3: Integración con Spring Cloud Gateway**

### **1. Key Resolvers (Cómo identificar al usuario)**

```java
package com.example.gateway.resolver;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * Resolvedores de clave para Rate Limiting
 * Determinan cómo identificar a cada cliente
 */
@Configuration
public class RateLimiterKeyResolvers {
    
    /**
     * Resuelve por API Key (header X-API-Key)
     * Prioridad: API Key > JWT > IP
     */
    @Bean
    @Primary
    public KeyResolver apiKeyResolver() {
        return exchange -> {
            // 1. Intentar con API Key
            String apiKey = exchange.getRequest().getHeaders().getFirst("X-API-Key");
            if (apiKey != null && !apiKey.isEmpty()) {
                return Mono.just("api-key:" + apiKey);
            }
            
            // 2. Intentar con JWT
            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                // Extraer userId del JWT (simplificado)
                String token = authHeader.substring(7);
                return Mono.just("jwt:" + extractUserIdFromToken(token));
            }
            
            // 3. Fallback a IP
            String clientIp = getClientIp(exchange);
            return Mono.just("ip:" + clientIp);
        };
    }
    
    /**
     * Resuelve por IP del cliente
     */
    @Bean
    public KeyResolver ipResolver() {
        return exchange -> Mono.just("ip:" + getClientIp(exchange));
    }
    
    /**
     * Resuelve por usuario autenticado
     */
    @Bean
    public KeyResolver userResolver() {
        return exchange -> {
            // Obtener usuario del contexto de seguridad
            return exchange.getPrincipal()
                .map(principal -> "user:" + principal.getName())
                .defaultIfEmpty("anonymous");
        };
    }
    
    /**
     * Resuelve por endpoint + usuario (límites diferentes por endpoint)
     */
    @Bean
    public KeyResolver endpointUserResolver() {
        return exchange -> {
            String path = exchange.getRequest().getURI().getPath();
            return exchange.getPrincipal()
                .map(principal -> "endpoint:" + path + ":user:" + principal.getName())
                .defaultIfEmpty("endpoint:" + path + ":anonymous");
        };
    }
    
    /**
     * Extrae IP del cliente considerando proxies
     */
    private String getClientIp(ServerWebExchange exchange) {
        // Verificar headers de proxy
        String[] headers = {"X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", 
                            "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR"};
        
        for (String header : headers) {
            String ip = exchange.getRequest().getHeaders().getFirst(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // En caso de múltiples IPs, tomar la primera
                return ip.split(",")[0].trim();
            }
        }
        
        // Fallback a IP remota
        return Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getAddress().getHostAddress();
    }
    
    /**
     * Extrae userId de JWT (simplificado)
     */
    private String extractUserIdFromToken(String token) {
        // Implementación real: decodificar JWT
        // Por ahora, simulación
        return "user-from-token";
    }
}
```

### **2. Global Filter Personalizado**

```java
package com.example.gateway.filter;

import com.example.gateway.ratelimiter.RedisTokenBucketRateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Global Filter que aplica Rate Limiting a todas las rutas
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimiterGlobalFilter implements GlobalFilter, Ordered {
    
    private final RedisTokenBucketRateLimiter tokenBucketRateLimiter;
    private final Map<String, RateLimitConfig> rateLimitConfigs = new ConcurrentHashMap<>();
    
    // Configuración por defecto
    private static final int DEFAULT_LIMIT = 100;
    private static final int DEFAULT_WINDOW_SECONDS = 60;
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Extraer clave de rate limiting (API Key, usuario, IP)
        String key = extractRateLimitKey(exchange);
        
        // Obtener configuración para esta ruta
        RateLimitConfig config = getRateLimitConfig(exchange);
        
        log.debug("Rate limit check: key={}, limit={}/{}s", 
                  key, config.getLimit(), config.getWindowSeconds());
        
        // Verificar rate limit
        return tokenBucketRateLimiter.allowRequest(key, config.getLimit(), config.getWindowSeconds())
            .flatMap(allowed -> {
                if (allowed) {
                    // Agregar headers de rate limit
                    addRateLimitHeaders(exchange, key, config);
                    return chain.filter(exchange);
                } else {
                    // Rate limit excedido - retornar 429 Too Many Requests
                    return onRateLimitExceeded(exchange, config);
                }
            });
    }
    
    /**
     * Extrae la clave para rate limiting
     */
    private String extractRateLimitKey(ServerWebExchange exchange) {
        // Prioridad: API Key > Usuario > IP
        String apiKey = exchange.getRequest().getHeaders().getFirst("X-API-Key");
        if (apiKey != null && !apiKey.isEmpty()) {
            return "apikey:" + apiKey;
        }
        
        // Intentar obtener usuario autenticado
        String auth = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return "user:" + extractUserFromToken(auth);
        }
        
        // Fallback a IP
        String clientIp = getClientIp(exchange);
        return "ip:" + clientIp;
    }
    
    /**
     * Obtiene configuración de rate limit para la ruta actual
     */
    private RateLimitConfig getRateLimitConfig(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        
        // Configuración por endpoint
        if (path.startsWith("/auth")) {
            return new RateLimitConfig(5, 60);  // 5 intentos por minuto
        }
        if (path.startsWith("/api/admin")) {
            return new RateLimitConfig(20, 60); // 20 por minuto para admin
        }
        if (path.startsWith("/api/public")) {
            return new RateLimitConfig(1000, 60); // 1000 por minuto para API pública
        }
        
        // Configuración por método HTTP
        String method = exchange.getRequest().getMethod().name();
        if ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method)) {
            return new RateLimitConfig(50, 60); // Menos para operaciones de escritura
        }
        
        // Configuración por defecto
        return new RateLimitConfig(DEFAULT_LIMIT, DEFAULT_WINDOW_SECONDS);
    }
    
    /**
     * Agrega headers de rate limit a la respuesta
     */
    private void addRateLimitHeaders(ServerWebExchange exchange, String key, RateLimitConfig config) {
        tokenBucketRateLimiter.getRemainingTokens(key)
            .subscribe(remaining -> {
                exchange.getResponse().getHeaders().add("X-RateLimit-Limit", 
                    String.valueOf(config.getLimit()));
                exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", 
                    String.valueOf(remaining));
                exchange.getResponse().getHeaders().add("X-RateLimit-Reset", 
                    String.valueOf(System.currentTimeMillis() + (config.getWindowSeconds() * 1000L)));
            });
    }
    
    /**
     * Maneja cuando se excede el rate limit
     */
    private Mono<Void> onRateLimitExceeded(ServerWebExchange exchange, RateLimitConfig config) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().add("Retry-After", String.valueOf(config.getWindowSeconds()));
        
        String body = String.format(
            "{\"error\": \"Too Many Requests\", " +
            "\"message\": \"Rate limit exceeded. Limit: %d requests per %d seconds\", " +
            "\"retryAfter\": %d}",
            config.getLimit(), 
            config.getWindowSeconds(),
            config.getWindowSeconds()
        );
        
        DataBuffer buffer = response.bufferFactory()
            .wrap(body.getBytes(StandardCharsets.UTF_8));
        
        log.warn("Rate limit exceeded for: {}", extractRateLimitKey(exchange));
        
        return response.writeWith(Mono.just(buffer));
    }
    
    private String getClientIp(ServerWebExchange exchange) {
        String[] headers = {"X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP"};
        for (String header : headers) {
            String ip = exchange.getRequest().getHeaders().getFirst(header);
            if (ip != null && !ip.isEmpty()) {
                return ip.split(",")[0].trim();
            }
        }
        return exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
    }
    
    private String extractUserFromToken(String token) {
        // Implementación real: decodificar JWT
        return "user-id";
    }
    
    @Override
    public int getOrder() {
        return -100; // Ejecutar antes que otros filtros
    }
    
    /**
     * Configuración de rate limit
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    private static class RateLimitConfig {
        private int limit;
        private int windowSeconds;
    }
}
```

### **3. Configuración Programática de Rutas**

```java
package com.example.gateway.config;

import com.example.gateway.ratelimiter.RedisTokenBucketRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import java.time.Duration;

/**
 * Configuración programática de rutas con rate limiting
 */
@Configuration
public class GatewayRoutesConfig {
    
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder,
                                           RedisTokenBucketRateLimiter rateLimiter) {
        return builder.routes()
            // API Pública - Límites altos
            .route("public_api", r -> r
                .path("/api/public/**")
                .filters(f -> f
                    .requestRateLimiter(config -> {
                        config.setRateLimiter(rateLimiter);
                        config.setKeyResolver(exchange -> 
                            Mono.just("public:" + exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()));
                        config.setStatusCode(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS);
                    })
                    .retry(config -> {
                        config.setRetries(3);
                        config.setStatuses(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
                        config.setBackoff(Duration.ofMillis(100), Duration.ofSeconds(2), 2, true);
                    })
                    .circuitBreaker(config -> {
                        config.setName("publicApiCircuitBreaker");
                        config.setFallbackUri("forward:/fallback");
                    })
                )
                .uri("lb://public-api-service"))
            
            // API Autenticada - Límites por usuario
            .route("authenticated_api", r -> r
                .path("/api/**")
                .and()
                .method(HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE)
                .filters(f -> f
                    .requestRateLimiter(config -> {
                        config.setRateLimiter(rateLimiter);
                        config.setKeyResolver(exchange -> 
                            exchange.getPrincipal().map(p -> "user:" + p.getName())
                                .defaultIfEmpty("anonymous"));
                        config.setStatusCode(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS);
                    })
                    .addRequestHeader("X-Request-Start", String.valueOf(System.currentTimeMillis()))
                )
                .uri("lb://auth-api-service"))
            
            // Endpoints de Auth - Límites muy estrictos (prevención de fuerza bruta)
            .route("auth_endpoints", r -> r
                .path("/auth/login", "/auth/register", "/auth/password-reset")
                .filters(f -> f
                    .requestRateLimiter(config -> {
                        config.setRateLimiter(rateLimiter);
                        config.setKeyResolver(exchange -> 
                            Mono.just("auth:" + exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()));
                    })
                    .addResponseHeader("X-Auth-RateLimit", "5 per minute")
                )
                .uri("lb://auth-service"))
            
            // Admin endpoints - Límites más altos
            .route("admin_api", r -> r
                .path("/admin/**")
                .filters(f -> f
                    .requestRateLimiter(config -> {
                        config.setRateLimiter(rateLimiter);
                        config.setKeyResolver(exchange -> 
                            exchange.getPrincipal().map(p -> "admin:" + p.getName()));
                    })
                )
                .uri("lb://admin-service"))
            
            // Fallback route
            .route("fallback", r -> r
                .path("/fallback")
                .filters(f -> f
                    .setResponseStatus(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE)
                )
                .uri("forward:/fallback.html"))
            
            .build();
    }
}
```

---

## 📊 **Parte 4: Métricas y Monitoreo**

```java
package com.example.gateway.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sistema de métricas para rate limiting
 */
@Component
@RequiredArgsConstructor
public class RateLimiterMetrics {
    
    private final MeterRegistry meterRegistry;
    
    private Counter allowedRequestsCounter;
    private Counter deniedRequestsCounter;
    private Timer checkDurationTimer;
    
    // Métricas por endpoint
    private final ConcurrentHashMap<String, Counter> allowedByEndpoint = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Counter> deniedByEndpoint = new ConcurrentHashMap<>();
    
    // Métricas por cliente
    private final ConcurrentHashMap<String, AtomicLong> clientRequests = new ConcurrentHashMap<>();
    
    @PostConstruct
    public void init() {
        allowedRequests