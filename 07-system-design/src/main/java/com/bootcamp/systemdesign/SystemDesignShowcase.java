package com.bootcamp.systemdesign;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * ============================================================================
 * SYSTEM DESIGN TEMELLERİ - Senior Developer Bootcamp
 * ============================================================================
 *
 * Bir senior developer'ın system design mülakatında ve günlük işte
 * bilmesi gereken temel kavramlar ve implementasyonlar:
 *
 * 1. RATE LIMITER          - Token Bucket, Sliding Window
 * 2. CONSISTENT HASHING   - Distributed systems için key dağıtımı
 * 3. LOAD BALANCER         - Round Robin, Weighted, Least Connections
 * 4. CIRCUIT BREAKER       - Hata toleransı
 * 5. URL SHORTENER         - System design klasik sorusu
 * 6. BLOOM FILTER          - Probabilistic data structure
 * 7. CAP THEOREM           - Consistency, Availability, Partition Tolerance
 * 8. SCALABILITY PATTERNS  - Horizontal/Vertical, Sharding, Replication
 * ============================================================================
 */
public class SystemDesignShowcase {

    // ========================================================================
    // 1. RATE LIMITER - Token Bucket Algorithm
    // ========================================================================
    // API Gateway'lerde istekleri sınırlamak için kullanılır.
    // Gerçek dünya: API rate limiting, DDoS koruması

    static class TokenBucketRateLimiter {
        private final int maxTokens;
        private final int refillRate; // tokens per second
        private double currentTokens;
        private long lastRefillTimestamp;

        TokenBucketRateLimiter(int maxTokens, int refillRate) {
            this.maxTokens = maxTokens;
            this.refillRate = refillRate;
            this.currentTokens = maxTokens;
            this.lastRefillTimestamp = System.nanoTime();
        }

        synchronized boolean allowRequest() {
            refillTokens();
            if (currentTokens >= 1) {
                currentTokens--;
                return true;
            }
            return false;
        }

        private void refillTokens() {
            long now = System.nanoTime();
            double elapsed = (now - lastRefillTimestamp) / 1_000_000_000.0;
            currentTokens = Math.min(maxTokens, currentTokens + elapsed * refillRate);
            lastRefillTimestamp = now;
        }
    }

    // Sliding Window Rate Limiter
    static class SlidingWindowRateLimiter {
        private final int maxRequests;
        private final long windowSizeMs;
        private final Queue<Long> requestTimestamps = new ConcurrentLinkedQueue<>();

        SlidingWindowRateLimiter(int maxRequests, long windowSizeMs) {
            this.maxRequests = maxRequests;
            this.windowSizeMs = windowSizeMs;
        }

        synchronized boolean allowRequest() {
            long now = System.currentTimeMillis();
            // Eski istekleri temizle
            while (!requestTimestamps.isEmpty() && now - requestTimestamps.peek() > windowSizeMs) {
                requestTimestamps.poll();
            }
            if (requestTimestamps.size() < maxRequests) {
                requestTimestamps.add(now);
                return true;
            }
            return false;
        }
    }

    // ========================================================================
    // 2. CONSISTENT HASHING
    // ========================================================================
    // Distributed cache ve database sharding'de kullanılır.
    // Node eklendiğinde/çıkarıldığında minimum key redistribution sağlar.

    static class ConsistentHashing {
        private final TreeMap<Long, String> ring = new TreeMap<>();
        private final int virtualNodes; // Her fiziksel node için sanal node sayısı

        ConsistentHashing(int virtualNodes) {
            this.virtualNodes = virtualNodes;
        }

        void addNode(String node) {
            for (int i = 0; i < virtualNodes; i++) {
                long hash = hash(node + "-vn-" + i);
                ring.put(hash, node);
            }
            System.out.println("  Added node: " + node + " (" + virtualNodes + " virtual nodes)");
        }

        void removeNode(String node) {
            for (int i = 0; i < virtualNodes; i++) {
                long hash = hash(node + "-vn-" + i);
                ring.remove(hash);
            }
            System.out.println("  Removed node: " + node);
        }

        String getNode(String key) {
            if (ring.isEmpty()) return null;
            long hash = hash(key);
            // Saat yönünde ilk node'u bul
            Map.Entry<Long, String> entry = ring.ceilingEntry(hash);
            return (entry != null) ? entry.getValue() : ring.firstEntry().getValue();
        }

        private long hash(String key) {
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] digest = md.digest(key.getBytes(StandardCharsets.UTF_8));
                return ((long) (digest[0] & 0xFF) << 24) | ((long) (digest[1] & 0xFF) << 16)
                        | ((long) (digest[2] & 0xFF) << 8) | (digest[3] & 0xFF);
            } catch (Exception e) {
                return key.hashCode();
            }
        }
    }

    // ========================================================================
    // 3. LOAD BALANCER
    // ========================================================================

    interface LoadBalancer {
        String getNextServer();
    }

    // Round Robin
    static class RoundRobinLB implements LoadBalancer {
        private final List<String> servers;
        private final AtomicInteger index = new AtomicInteger(0);

        RoundRobinLB(List<String> servers) { this.servers = new ArrayList<>(servers); }

        @Override
        public String getNextServer() {
            int idx = index.getAndUpdate(i -> (i + 1) % servers.size());
            return servers.get(idx);
        }
    }

    // Weighted Round Robin
    static class WeightedRoundRobinLB implements LoadBalancer {
        private final List<String> weightedServers = new ArrayList<>();
        private final AtomicInteger index = new AtomicInteger(0);

        WeightedRoundRobinLB(Map<String, Integer> serverWeights) {
            serverWeights.forEach((server, weight) -> {
                for (int i = 0; i < weight; i++) {
                    weightedServers.add(server);
                }
            });
        }

        @Override
        public String getNextServer() {
            int idx = index.getAndUpdate(i -> (i + 1) % weightedServers.size());
            return weightedServers.get(idx);
        }
    }

    // ========================================================================
    // 4. CIRCUIT BREAKER (Simplified)
    // ========================================================================
    // Hatalı servislere istek göndermeyi durdurur, sistemi korur.
    // States: CLOSED → OPEN → HALF_OPEN → CLOSED

    static class CircuitBreaker {
        enum State { CLOSED, OPEN, HALF_OPEN }

        private State state = State.CLOSED;
        private int failureCount = 0;
        private final int failureThreshold;
        private final long resetTimeoutMs;
        private long lastFailureTime;
        private final int halfOpenMaxAttempts;
        private int halfOpenAttempts = 0;

        CircuitBreaker(int failureThreshold, long resetTimeoutMs) {
            this.failureThreshold = failureThreshold;
            this.resetTimeoutMs = resetTimeoutMs;
            this.halfOpenMaxAttempts = 3;
        }

        <T> T execute(Callable<T> action) throws Exception {
            if (state == State.OPEN) {
                if (System.currentTimeMillis() - lastFailureTime > resetTimeoutMs) {
                    state = State.HALF_OPEN;
                    halfOpenAttempts = 0;
                    System.out.println("  [CB] State: OPEN → HALF_OPEN");
                } else {
                    throw new RuntimeException("Circuit is OPEN - request rejected");
                }
            }

            try {
                T result = action.call();
                onSuccess();
                return result;
            } catch (Exception e) {
                onFailure();
                throw e;
            }
        }

        private void onSuccess() {
            if (state == State.HALF_OPEN) {
                state = State.CLOSED;
                System.out.println("  [CB] State: HALF_OPEN → CLOSED (recovered)");
            }
            failureCount = 0;
        }

        private void onFailure() {
            failureCount++;
            lastFailureTime = System.currentTimeMillis();

            if (state == State.HALF_OPEN || failureCount >= failureThreshold) {
                state = State.OPEN;
                System.out.println("  [CB] State: → OPEN (failures: " + failureCount + ")");
            }
        }

        State getState() { return state; }
    }

    // ========================================================================
    // 5. URL SHORTENER (Mini System Design)
    // ========================================================================
    static class UrlShortener {
        private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        private final Map<String, String> shortToLong = new ConcurrentHashMap<>();
        private final Map<String, String> longToShort = new ConcurrentHashMap<>();
        private final AtomicInteger counter = new AtomicInteger(100000);

        String shorten(String longUrl) {
            if (longToShort.containsKey(longUrl)) {
                return longToShort.get(longUrl);
            }
            int id = counter.incrementAndGet();
            String shortCode = encode(id);
            String shortUrl = "https://short.url/" + shortCode;
            shortToLong.put(shortCode, longUrl);
            longToShort.put(longUrl, shortUrl);
            return shortUrl;
        }

        String resolve(String shortCode) {
            return shortToLong.getOrDefault(shortCode, "URL not found");
        }

        private String encode(int num) {
            StringBuilder sb = new StringBuilder();
            while (num > 0) {
                sb.append(BASE62.charAt(num % 62));
                num /= 62;
            }
            return sb.reverse().toString();
        }
    }

    // ========================================================================
    // 6. BLOOM FILTER (Probabilistic Data Structure)
    // ========================================================================
    // "Kesinlikle yok" veya "muhtemelen var" cevabı verir.
    // Kullanım: Spam filtresi, cache miss önleme, duplicate tespiti

    static class BloomFilter {
        private final BitSet bitSet;
        private final int size;
        private final int hashCount;

        BloomFilter(int expectedElements, double falsePositiveRate) {
            this.size = optimalSize(expectedElements, falsePositiveRate);
            this.hashCount = optimalHashCount(size, expectedElements);
            this.bitSet = new BitSet(size);
        }

        void add(String element) {
            for (int i = 0; i < hashCount; i++) {
                int hash = getHash(element, i);
                bitSet.set(Math.abs(hash % size));
            }
        }

        boolean mightContain(String element) {
            for (int i = 0; i < hashCount; i++) {
                int hash = getHash(element, i);
                if (!bitSet.get(Math.abs(hash % size))) {
                    return false; // Kesinlikle yok!
                }
            }
            return true; // Muhtemelen var
        }

        private int getHash(String element, int seed) {
            return (element.hashCode() * 31 + seed) ^ (seed * 37);
        }

        private static int optimalSize(int n, double p) {
            return (int) (-n * Math.log(p) / (Math.log(2) * Math.log(2)));
        }

        private static int optimalHashCount(int m, int n) {
            return Math.max(1, (int) Math.round((double) m / n * Math.log(2)));
        }
    }

    // ========================================================================
    // 7. SYSTEM DESIGN KAVRAMLARI
    // ========================================================================
    static void systemDesignConcepts() {
        System.out.println("\n--- System Design Key Concepts ---");
        System.out.println("""
              ╔═══════════════════════════════════════════════════════════════════╗
              ║                    CAP THEOREM                                   ║
              ╠═══════════════════════════════════════════════════════════════════╣
              ║ Distributed sistemlerde aynı anda sadece 2'sini garanti          ║
              ║ edebilirsin:                                                     ║
              ║                                                                  ║
              ║ C - Consistency  : Her okuma en son yazılanı döner               ║
              ║ A - Availability : Her istek cevap alır                          ║
              ║ P - Partition    : Ağ bölünmesine dayanıklılık                   ║
              ║   Tolerance                                                      ║
              ║                                                                  ║
              ║ CP: MongoDB, HBase    (consistency + partition tolerance)         ║
              ║ AP: Cassandra, DynamoDB (availability + partition tolerance)      ║
              ║ CA: Geleneksel RDBMS   (tek node'da)                             ║
              ╠═══════════════════════════════════════════════════════════════════╣
              ║                  SCALABILITY PATTERNS                             ║
              ╠═══════════════════════════════════════════════════════════════════╣
              ║ 1. Horizontal Scaling : Daha fazla makine ekle                   ║
              ║ 2. Vertical Scaling   : Mevcut makineyi güçlendir                ║
              ║ 3. Database Sharding  : Veriyi parçalara ayır                    ║
              ║ 4. Read Replicas      : Okuma trafiğini dağıt                    ║
              ║ 5. Caching Layers     : Redis, Memcached                         ║
              ║ 6. CDN                : Statik içerik dağıtımı                   ║
              ║ 7. Message Queues     : Asenkron işleme                          ║
              ║ 8. Microservices      : Bağımsız ölçekleme                       ║
              ╠═══════════════════════════════════════════════════════════════════╣
              ║                  LATENCY NUMBERS                                 ║
              ╠═══════════════════════════════════════════════════════════════════╣
              ║ L1 cache reference      : 0.5 ns                                ║
              ║ L2 cache reference      : 7 ns                                  ║
              ║ Main memory reference   : 100 ns                                ║
              ║ SSD random read         : 150 µs                                ║
              ║ HDD seek               : 10 ms                                  ║
              ║ Network round trip      : 500 µs (same datacenter)              ║
              ║ Network round trip      : 150 ms (cross-continent)              ║
              ╚═══════════════════════════════════════════════════════════════════╝
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) throws Exception {
        System.out.println("=== System Design Demo ===\n");

        // Rate Limiter
        System.out.println("--- 1. Rate Limiter ---");
        TokenBucketRateLimiter rateLimiter = new TokenBucketRateLimiter(5, 2);
        for (int i = 0; i < 8; i++) {
            System.out.println("  Request " + i + ": " + (rateLimiter.allowRequest() ? "✅ Allowed" : "❌ Rejected"));
        }

        // Consistent Hashing
        System.out.println("\n--- 2. Consistent Hashing ---");
        ConsistentHashing ch = new ConsistentHashing(100);
        ch.addNode("Server-A");
        ch.addNode("Server-B");
        ch.addNode("Server-C");
        System.out.println("  user:1 → " + ch.getNode("user:1"));
        System.out.println("  user:2 → " + ch.getNode("user:2"));
        System.out.println("  user:3 → " + ch.getNode("user:3"));
        ch.removeNode("Server-B");
        System.out.println("  After removing Server-B:");
        System.out.println("  user:1 → " + ch.getNode("user:1"));

        // Load Balancer
        System.out.println("\n--- 3. Load Balancer ---");
        LoadBalancer lb = new RoundRobinLB(List.of("web-1", "web-2", "web-3"));
        for (int i = 0; i < 6; i++) {
            System.out.println("  Request → " + lb.getNextServer());
        }

        // Circuit Breaker
        System.out.println("\n--- 4. Circuit Breaker ---");
        CircuitBreaker cb = new CircuitBreaker(3, 1000);
        for (int i = 0; i < 5; i++) {
            try {
                cb.execute(() -> { throw new RuntimeException("Service down"); });
            } catch (Exception e) {
                System.out.println("  Attempt " + i + ": " + e.getMessage() + " [State: " + cb.getState() + "]");
            }
        }

        // URL Shortener
        System.out.println("\n--- 5. URL Shortener ---");
        UrlShortener shortener = new UrlShortener();
        String shortUrl = shortener.shorten("https://www.example.com/very/long/url/path");
        System.out.println("  Short: " + shortUrl);
        System.out.println("  Resolve: " + shortener.resolve(shortUrl.substring(shortUrl.lastIndexOf("/") + 1)));

        // Bloom Filter
        System.out.println("\n--- 6. Bloom Filter ---");
        BloomFilter filter = new BloomFilter(1000, 0.01);
        filter.add("user@email.com");
        filter.add("spam@bad.com");
        System.out.println("  Contains 'user@email.com': " + filter.mightContain("user@email.com")); // true
        System.out.println("  Contains 'unknown@test.com': " + filter.mightContain("unknown@test.com")); // false (probably)

        // Concepts
        systemDesignConcepts();
    }
}

