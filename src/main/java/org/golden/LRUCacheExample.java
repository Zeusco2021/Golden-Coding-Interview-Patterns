package org.golden;

import java.util.LinkedHashSet;

public class LRUCacheExample {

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

        public SimpleCache(int maxSize) {
            this.cache = new LinkedHashSet<>();
            this.maxSize = maxSize;
        }

        public void add(T element) {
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

        public boolean contains(T element) {
            return cache.contains(element);
        }

        public void printCache() {
            System.out.println("Cache: " + cache);
        }
    }
}
