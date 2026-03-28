package org.golden;

import java.util.LinkedHashSet;

/*
* That line creates a private mutex used by the synchronized (lock) blocks.
* Purpose and reasons:
* Purpose: serialize access to the LinkedHashSet so add, contains and printCache are thread-safe and avoid race conditions.
* Why a dedicated new Object() instead of synchronized(this) or synchronized(cache):
* The private lock cannot be accessed or locked by external code, preventing accidental external interference or deadlocks.
*If cache were exposed, other code could synchronize on it; using a private lock avoids that.
*
* Why final: ensures the same lock object is used for the life of the instance.
* Alternatives: ReentrantLock, synchronized methods (locks on this), or concurrent collections / LinkedHashMap with accessOrder =
* true and a proper eviction strategy.
* Short summary: the line creates a simple, private monitor to make the cache operations thread-safe and to avoid exposing the monitor
*  to callers.*/

public class LRUCacheSyncronizedExample {

    public static void main(String[] args) {
        SimpleCache<String> cache = new SimpleCache<>(3);

        cache.add("Request1");
        cache.add("Request2");
        cache.add("Request3");
        cache.printCache();  // [Request1, Request2, Request3]

        cache.add("Request4");  // Evicta Request1
        cache.printCache();  // [Request2, Request3, Request4]

        cache.contains("Request2");
        cache.add("Request5");  // Evicta Request3
        cache.printCache();  // [Request2, Request4, Request5]
    }

    // Simulación de cache LRU usando LinkedHashSet
    static class SimpleCache<T> {
        private final LinkedHashSet<T> cache;
        private final int maxSize;
        // Lock para control de concurrencia

        private final Object lock = new Object();

        public SimpleCache(int maxSize) {
            this.cache = new LinkedHashSet<>();
            this.maxSize = maxSize;
        }

        /*
        * Time complexity: average O(1) per add call; worst-case O(n) (hash-collision pathologically).
        * Reason: operations used — cache.contains, cache.remove, cache.add — are O(1) on a LinkedHashSet on average.
        * cache.iterator().next() to fetch the oldest element is O(1).
        * In the worst case (many hash collisions) hash-based set operations degrade to O(n).
Space   * complexity: O(n) (stores up to maxSize elements).
        * */
        public void add(T element) {
            synchronized (lock) {
                if (cache.contains(element)) {
                    // Remover y reinsertar para mantener orden de uso
                    cache.remove(element);
                } else if (cache.size() >= maxSize) {
                    // Remover el más antiguo (primero)
                    T oldest = cache.iterator().next();
                    cache.remove(oldest);
                    System.out.println("Cache evicted: " + oldest);
                }
                cache.add(element);
            }
        }

        public boolean contains(T element) {
            synchronized (lock) {
                boolean present = cache.contains(element);
                if (present) {
                    // Actualizar orden de uso: mover al final (más reciente)
                    cache.remove(element);
                    cache.add(element);
                }
                return present;
            }
        }

        public void printCache() {
            synchronized (lock) {
                System.out.println("Cache: " + cache);
            }
        }
    }
}
