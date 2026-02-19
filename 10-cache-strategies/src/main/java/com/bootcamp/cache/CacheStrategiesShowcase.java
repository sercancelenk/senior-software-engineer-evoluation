package com.bootcamp.cache;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;

/**
 * ============================================================================
 * CACHE STRATEJİLERİ - Senior Developer Bootcamp
 * ============================================================================
 *
 * 1. CACHE PATTERNS
 *    - Cache-Aside (Lazy Loading)
 *    - Write-Through
 *    - Write-Behind (Write-Back)
 *    - Read-Through
 *    - Refresh-Ahead
 *
 * 2. EVICTION POLICIES
 *    - LRU (Least Recently Used)
 *    - LFU (Least Frequently Used)
 *    - TTL (Time To Live)
 *    - FIFO (First In First Out)
 *
 * 3. CACHE PROBLEMS
 *    - Cache Stampede (Thundering Herd)
 *    - Cache Penetration
 *    - Cache Avalanche
 *    - Cache Inconsistency
 *
 * 4. DISTRIBUTED CACHE
 *    - Redis
 *    - Memcached
 *    - Caffeine (local)
 * ============================================================================
 */
public class CacheStrategiesShowcase {

    // ========================================================================
    // 1. LRU CACHE (Least Recently Used)
    // ========================================================================
    static class LRUCache<K, V> {
        private final int capacity;
        private final Map<K, Node<K, V>> map;
        private final Node<K, V> head;
        private final Node<K, V> tail;

        static class Node<K, V> {
            K key;
            V value;
            Node<K, V> prev, next;

            Node(K key, V value) { this.key = key; this.value = value; }
        }

        LRUCache(int capacity) {
            this.capacity = capacity;
            this.map = new HashMap<>();
            this.head = new Node<>(null, null);
            this.tail = new Node<>(null, null);
            head.next = tail;
            tail.prev = head;
        }

        V get(K key) {
            Node<K, V> node = map.get(key);
            if (node == null) return null;
            moveToHead(node);
            return node.value;
        }

        void put(K key, V value) {
            Node<K, V> node = map.get(key);
            if (node != null) {
                node.value = value;
                moveToHead(node);
            } else {
                if (map.size() >= capacity) {
                    Node<K, V> evicted = removeTail();
                    map.remove(evicted.key);
                    System.out.println("  [LRU] Evicted: " + evicted.key);
                }
                node = new Node<>(key, value);
                map.put(key, node);
                addToHead(node);
            }
        }

        private void moveToHead(Node<K, V> node) {
            removeNode(node);
            addToHead(node);
        }

        private void addToHead(Node<K, V> node) {
            node.next = head.next;
            node.prev = head;
            head.next.prev = node;
            head.next = node;
        }

        private void removeNode(Node<K, V> node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
        }

        private Node<K, V> removeTail() {
            Node<K, V> node = tail.prev;
            removeNode(node);
            return node;
        }

        int size() { return map.size(); }
    }

    // ========================================================================
    // 2. TTL CACHE (Time To Live)
    // ========================================================================
    static class TTLCache<K, V> {
        private final Map<K, CacheEntry<V>> cache = new ConcurrentHashMap<>();
        private final long defaultTtlMs;

        record CacheEntry<V>(V value, long expiryTime) {
            boolean isExpired() { return System.currentTimeMillis() > expiryTime; }
        }

        TTLCache(long defaultTtlMs) {
            this.defaultTtlMs = defaultTtlMs;
        }

        void put(K key, V value) {
            put(key, value, defaultTtlMs);
        }

        void put(K key, V value, long ttlMs) {
            cache.put(key, new CacheEntry<>(value, System.currentTimeMillis() + ttlMs));
        }

        Optional<V> get(K key) {
            CacheEntry<V> entry = cache.get(key);
            if (entry == null) return Optional.empty();
            if (entry.isExpired()) {
                cache.remove(key);
                System.out.println("  [TTL] Expired: " + key);
                return Optional.empty();
            }
            return Optional.of(entry.value());
        }

        void evictExpired() {
            cache.entrySet().removeIf(e -> e.getValue().isExpired());
        }
    }

    // ========================================================================
    // 3. CACHE-ASIDE PATTERN (Lazy Loading)
    // ========================================================================
    // En yaygın cache pattern'ı:
    // 1. Cache'e bak
    // 2. Yoksa DB'den al, cache'e yaz
    // 3. Varsa cache'ten döndür

    static class CacheAsideService<K, V> {
        private final Map<K, V> cache;
        private final Function<K, V> dataLoader; // DB call simulator

        CacheAsideService(Map<K, V> cache, Function<K, V> dataLoader) {
            this.cache = cache;
            this.dataLoader = dataLoader;
        }

        V get(K key) {
            // 1. Cache'e bak
            V value = cache.get(key);
            if (value != null) {
                System.out.println("  [Cache] HIT: " + key);
                return value;
            }

            // 2. Cache MISS → DB'den yükle
            System.out.println("  [Cache] MISS: " + key + " → Loading from DB");
            value = dataLoader.apply(key);

            // 3. Cache'e yaz
            if (value != null) {
                cache.put(key, value);
            }
            return value;
        }

        void invalidate(K key) {
            cache.remove(key);
            System.out.println("  [Cache] Invalidated: " + key);
        }

        void update(K key, V value) {
            // Write-through: Önce DB'ye yaz, sonra cache'i güncelle
            System.out.println("  [DB] Updated: " + key);
            cache.put(key, value);
            System.out.println("  [Cache] Updated: " + key);
        }
    }

    // ========================================================================
    // 4. WRITE-BEHIND CACHE (Async Write)
    // ========================================================================
    // Yazma işlemini asenkron yapar, daha hızlı response.
    // Veri kaybı riski var!

    static class WriteBehindCache<K, V> {
        private final Map<K, V> cache = new ConcurrentHashMap<>();
        private final Queue<Map.Entry<K, V>> writeQueue = new ConcurrentLinkedQueue<>();
        private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);

        WriteBehindCache() {
            // Periyodik olarak write queue'yu işle
            executor.scheduleAtFixedRate(this::flushWrites, 1, 1, TimeUnit.SECONDS);
        }

        void put(K key, V value) {
            cache.put(key, value); // Cache'e hemen yaz
            writeQueue.offer(Map.entry(key, value)); // DB yazımını kuyruğa ekle
            System.out.println("  [Write-Behind] Cached: " + key + " (DB write queued)");
        }

        V get(K key) {
            return cache.get(key);
        }

        private void flushWrites() {
            Map.Entry<K, V> entry;
            while ((entry = writeQueue.poll()) != null) {
                System.out.println("  [Write-Behind] Flushing to DB: " + entry.getKey());
                // Simulate DB write
            }
        }

        void shutdown() {
            flushWrites(); // Son yazıları flush et
            executor.shutdown();
        }
    }

    // ========================================================================
    // 5. CACHE STAMPEDE PROTECTION
    // ========================================================================
    // Popüler bir key expire olduğunda yüzlerce istek aynı anda DB'ye gider.
    // Çözüm: Locking (Singleflight pattern)

    static class StampedeProtectedCache<K, V> {
        private final Map<K, V> cache = new ConcurrentHashMap<>();
        private final Map<K, CompletableFuture<V>> inFlight = new ConcurrentHashMap<>();
        private final Function<K, V> loader;

        StampedeProtectedCache(Function<K, V> loader) {
            this.loader = loader;
        }

        V get(K key) throws Exception {
            V cached = cache.get(key);
            if (cached != null) return cached;

            // Singleflight: Aynı key için sadece 1 DB sorgusu
            CompletableFuture<V> future = inFlight.computeIfAbsent(key, k ->
                    CompletableFuture.supplyAsync(() -> {
                        System.out.println("  [Stampede] Loading from DB: " + k + " (only once!)");
                        V value = loader.apply(k);
                        cache.put(k, value);
                        return value;
                    })
            );

            try {
                return future.get();
            } finally {
                inFlight.remove(key);
            }
        }
    }

    // ========================================================================
    // CACHE STRATEGY COMPARISON
    // ========================================================================
    static void cacheStrategyGuide() {
        System.out.println("\n--- Cache Strategy Selection Guide ---");
        System.out.println("""
              ┌──────────────────┬──────────────────────────────────────────────┐
              │ Pattern          │ Kullanım Senaryosu                           │
              ├──────────────────┼──────────────────────────────────────────────┤
              │ Cache-Aside      │ Genel amaçlı, en yaygın. Okuma ağırlıklı.  │
              │ Write-Through    │ Tutarlılık kritik. Her yazma cache + DB.    │
              │ Write-Behind     │ Yazma performansı kritik. Veri kaybı kabul. │
              │ Read-Through     │ Cache-aside benzeri, cache kendi yükler.    │
              │ Refresh-Ahead    │ Popüler key'leri expire olmadan yenile.     │
              ├──────────────────┼──────────────────────────────────────────────┤
              │ Eviction Policy  │ Senaryo                                     │
              ├──────────────────┼──────────────────────────────────────────────┤
              │ LRU              │ En son erişileni tut. Genel amaçlı.        │
              │ LFU              │ En sık erişileni tut. Popüler veriler.     │
              │ TTL              │ Zamana dayalı. API response cache.          │
              │ FIFO             │ Basit, sıralı eviction.                     │
              ├──────────────────┼──────────────────────────────────────────────┤
              │ Cache Tool       │ Senaryo                                     │
              ├──────────────────┼──────────────────────────────────────────────┤
              │ Caffeine         │ Local cache, JVM içi, çok hızlı            │
              │ Redis            │ Distributed cache, pub-sub, persistence    │
              │ Memcached        │ Basit key-value, horizontal scaling        │
              │ Hazelcast        │ Distributed, embedded/client-server        │
              └──────────────────┴──────────────────────────────────────────────┘
              
              CACHE INVALIDATION STRATEJİLERİ:
              1. TTL-based: Otomatik expire
              2. Event-based: Değişiklikte invalidate (CDC, messaging)
              3. Version-based: Cache key'e version ekle
              4. Write-through: Yazma anında güncelle
              5. Manual: Endpoint ile manuel invalidate
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) throws Exception {
        System.out.println("=== Cache Strategies Demo ===\n");

        // LRU Cache
        System.out.println("--- 1. LRU Cache ---");
        LRUCache<String, String> lru = new LRUCache<>(3);
        lru.put("user:1", "Alice");
        lru.put("user:2", "Bob");
        lru.put("user:3", "Charlie");
        lru.get("user:1"); // user:1 en son erişilen oldu
        lru.put("user:4", "Diana"); // user:2 evict edilir (LRU)
        System.out.println("  Get user:1 (should exist): " + lru.get("user:1"));
        System.out.println("  Get user:2 (should be evicted): " + lru.get("user:2"));

        // TTL Cache
        System.out.println("\n--- 2. TTL Cache ---");
        TTLCache<String, String> ttlCache = new TTLCache<>(500); // 500ms TTL
        ttlCache.put("session:1", "active");
        System.out.println("  Before TTL: " + ttlCache.get("session:1"));
        Thread.sleep(600);
        System.out.println("  After TTL: " + ttlCache.get("session:1"));

        // Cache-Aside
        System.out.println("\n--- 3. Cache-Aside ---");
        CacheAsideService<String, String> cacheAside = new CacheAsideService<>(
                new ConcurrentHashMap<>(),
                key -> "DB_VALUE_FOR_" + key
        );
        cacheAside.get("user:1"); // MISS
        cacheAside.get("user:1"); // HIT
        cacheAside.invalidate("user:1");
        cacheAside.get("user:1"); // MISS again

        // Stampede Protection
        System.out.println("\n--- 4. Stampede Protection ---");
        StampedeProtectedCache<String, String> stampedeCache = new StampedeProtectedCache<>(
                key -> { try { Thread.sleep(100); } catch (Exception e) {} return "LOADED_" + key; }
        );
        // 5 paralel istek, sadece 1 DB call
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            futures.add(CompletableFuture.runAsync(() -> {
                try { stampedeCache.get("popular:key"); }
                catch (Exception e) { e.printStackTrace(); }
            }));
        }
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

        cacheStrategyGuide();
    }
}

