package com.bootcamp.realworld;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/**
 * ============================================================================
 * REAL-WORLD PROBLEM SOLVING PATTERNS - Senior Developer Bootcamp
 * ============================================================================
 *
 * Production'da sıkça karşılaşılan problemler ve çözümleri.
 *
 * İÇİNDEKİLER:
 * 1. Rate Limiting (Token Bucket, Sliding Window)
 * 2. Idempotency Keys
 * 3. Dead Letter Queue (DLQ)
 * 4. Backpressure Handling
 * 5. Retry with Exponential Backoff
 * 6. Feature Flags
 * 7. Graceful Degradation
 * 8. Data Consistency Patterns
 * ============================================================================
 */
public class RealWorldPatternsShowcase {

    // ========================================================================
    // 1. RATE LIMITING
    // ========================================================================

    // Token Bucket Algorithm
    static class TokenBucket {
        private final int maxTokens;
        private final int refillRate; // tokens per second
        private double currentTokens;
        private long lastRefillTime;

        TokenBucket(int maxTokens, int refillRate) {
            this.maxTokens = maxTokens;
            this.refillRate = refillRate;
            this.currentTokens = maxTokens;
            this.lastRefillTime = System.nanoTime();
        }

        synchronized boolean tryAcquire() {
            refill();
            if (currentTokens >= 1) {
                currentTokens--;
                return true;
            }
            return false;
        }

        private void refill() {
            long now = System.nanoTime();
            double elapsed = (now - lastRefillTime) / 1_000_000_000.0;
            currentTokens = Math.min(maxTokens, currentTokens + elapsed * refillRate);
            lastRefillTime = now;
        }
    }

    // Sliding Window Counter
    static class SlidingWindowRateLimiter {
        private final int maxRequests;
        private final long windowSizeMs;
        private final ConcurrentLinkedDeque<Long> timestamps = new ConcurrentLinkedDeque<>();

        SlidingWindowRateLimiter(int maxRequests, long windowSizeMs) {
            this.maxRequests = maxRequests;
            this.windowSizeMs = windowSizeMs;
        }

        synchronized boolean tryAcquire() {
            long now = System.currentTimeMillis();
            // Eski timestamp'ları temizle
            while (!timestamps.isEmpty() && timestamps.peekFirst() < now - windowSizeMs) {
                timestamps.pollFirst();
            }
            if (timestamps.size() < maxRequests) {
                timestamps.addLast(now);
                return true;
            }
            return false;
        }
    }

    static void rateLimitingDemo() {
        System.out.println("=== 1. Rate Limiting ===\n");

        System.out.println("""
              RATE LIMITING ALGORİTMALARI:
              ┌───────────────────┬──────────────────────────────────────┐
              │ Token Bucket      │ Burst traffic'e izin verir           │
              │                   │ Smooth rate limiting                 │
              ├───────────────────┼──────────────────────────────────────┤
              │ Leaky Bucket      │ Sabit çıkış hızı                    │
              │                   │ Burst absorbe eder                  │
              ├───────────────────┼──────────────────────────────────────┤
              │ Fixed Window      │ Basit, boundary problemli            │
              ├───────────────────┼──────────────────────────────────────┤
              │ Sliding Window    │ Daha doğru, bellek kullanır          │
              ├───────────────────┼──────────────────────────────────────┤
              │ Sliding Window    │ Bellek optimize, yaklaşık            │
              │ Counter           │                                      │
              └───────────────────┴──────────────────────────────────────┘
              """);

        // Token Bucket demo
        TokenBucket bucket = new TokenBucket(5, 2); // 5 max, 2/sec refill
        System.out.println("  Token Bucket (5 max, 2/sec refill):");
        for (int i = 1; i <= 8; i++) {
            boolean allowed = bucket.tryAcquire();
            System.out.println("  Request " + i + ": " + (allowed ? "✅ Allowed" : "❌ Rate Limited"));
        }

        // Sliding Window demo
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(3, 1000);
        System.out.println("\n  Sliding Window (3 req/sec):");
        for (int i = 1; i <= 5; i++) {
            boolean allowed = limiter.tryAcquire();
            System.out.println("  Request " + i + ": " + (allowed ? "✅ Allowed" : "❌ Rate Limited"));
        }
    }

    // ========================================================================
    // 2. IDEMPOTENCY KEYS
    // ========================================================================
    static class IdempotencyStore<T> {
        private final Map<String, IdempotencyRecord<T>> store = new ConcurrentHashMap<>();

        record IdempotencyRecord<T>(T result, Instant createdAt, boolean processing) {}

        Optional<T> getIfProcessed(String key) {
            IdempotencyRecord<T> record = store.get(key);
            if (record != null && !record.processing()) {
                return Optional.of(record.result());
            }
            return Optional.empty();
        }

        boolean tryLock(String key) {
            return store.putIfAbsent(key,
                    new IdempotencyRecord<>(null, Instant.now(), true)) == null;
        }

        void complete(String key, T result) {
            store.put(key, new IdempotencyRecord<>(result, Instant.now(), false));
        }

        void remove(String key) {
            store.remove(key);
        }
    }

    static void idempotencyDemo() {
        System.out.println("\n=== 2. Idempotency Keys ===\n");

        System.out.println("""
              IDEMPOTENCY PATTERN:
              
              POST /payments
              Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000
              
              ┌──────────────────────────────────────────────────┐
              │ 1. Check: key zaten işlenmiş mi?                 │
              │    → Evet: Cached response döndür                │
              │    → Hayır: devam et                             │
              │                                                  │
              │ 2. Lock: key'i "processing" olarak işaretle      │
              │    → Concurrent request varsa 409 Conflict       │
              │                                                  │
              │ 3. Process: İşlemi yap                           │
              │                                                  │
              │ 4. Store: Sonucu key ile birlikte sakla           │
              │                                                  │
              │ 5. Return: Sonucu döndür                         │
              │                                                  │
              │ ⏰ TTL: Key'leri 24-48 saat sonra expire et       │
              └──────────────────────────────────────────────────┘
              """);

        IdempotencyStore<String> store = new IdempotencyStore<>();
        String idempotencyKey = "PAY-" + UUID.randomUUID();

        Function<String, String> processPayment = key -> {
            // 1. Check existing
            var existing = store.getIfProcessed(key);
            if (existing.isPresent()) {
                System.out.println("  → Cached result returned (idempotent!)");
                return existing.get();
            }

            // 2. Lock
            if (!store.tryLock(key)) {
                System.out.println("  → 409 Conflict (already processing)");
                return "CONFLICT";
            }

            try {
                // 3. Process
                String result = "Payment successful: $99.99";
                // 4. Store
                store.complete(key, result);
                return result;
            } catch (Exception e) {
                store.remove(key);
                throw e;
            }
        };

        System.out.println("  First call:  " + processPayment.apply(idempotencyKey));
        System.out.println("  Retry call:  " + processPayment.apply(idempotencyKey));
    }

    // ========================================================================
    // 3. RETRY WITH EXPONENTIAL BACKOFF
    // ========================================================================

    @FunctionalInterface
    interface RetryableOperation<T> {
        T execute() throws Exception;
    }

    static <T> T retryWithBackoff(RetryableOperation<T> operation, int maxRetries,
                                   long initialDelayMs, double multiplier, long maxDelayMs) throws Exception {
        int attempt = 0;
        while (true) {
            try {
                return operation.execute();
            } catch (Exception e) {
                attempt++;
                if (attempt >= maxRetries) {
                    System.out.println("    ❌ Max retries reached (" + maxRetries + ")");
                    throw e;
                }
                long delay = (long) Math.min(initialDelayMs * Math.pow(multiplier, attempt - 1), maxDelayMs);
                // Jitter ekle (thundering herd'ı önle)
                long jitter = (long) (delay * 0.2 * Math.random());
                long totalDelay = delay + jitter;

                System.out.printf("    ⚠️  Attempt %d failed: %s. Retrying in %dms...%n",
                        attempt, e.getMessage(), totalDelay);
                Thread.sleep(totalDelay);
            }
        }
    }

    static void retryPatternDemo() {
        System.out.println("\n=== 3. Retry with Exponential Backoff ===\n");

        System.out.println("""
              EXPONENTIAL BACKOFF + JITTER:
              Retry 1: 100ms + jitter
              Retry 2: 200ms + jitter
              Retry 3: 400ms + jitter
              Retry 4: 800ms + jitter (max 5000ms cap)
              
              → Jitter: Random delay ekleyerek thundering herd'ı önle
              → Max delay cap: Sonsuz beklemeyi önle
              
              RETRY NELERİ TEKRAR EDELİM:
              ✅ 5xx errors (server errors)
              ✅ Connection timeout
              ✅ Rate limited (429) → Retry-After header'a bak
              ❌ 4xx errors (client errors) → tekrar etme!
              ❌ Business logic errors → tekrar etme!
              """);

        AtomicInteger callCount = new AtomicInteger(0);
        try {
            String result = retryWithBackoff(() -> {
                int count = callCount.incrementAndGet();
                if (count < 3) throw new RuntimeException("Service unavailable");
                return "Success on attempt " + count;
            }, 5, 50, 2.0, 5000);
            System.out.println("  Result: " + result);
        } catch (Exception e) {
            System.out.println("  Failed: " + e.getMessage());
        }
    }

    // ========================================================================
    // 4. FEATURE FLAGS
    // ========================================================================
    static class FeatureFlagService {
        private final Map<String, FeatureFlag> flags = new ConcurrentHashMap<>();

        record FeatureFlag(boolean enabled, int rolloutPercentage, Set<String> allowedUsers) {}

        void register(String name, boolean enabled, int rolloutPercentage, String... allowedUsers) {
            flags.put(name, new FeatureFlag(enabled, rolloutPercentage, Set.of(allowedUsers)));
        }

        boolean isEnabled(String name, String userId) {
            FeatureFlag flag = flags.get(name);
            if (flag == null || !flag.enabled()) return false;

            // Whitelist check
            if (flag.allowedUsers().contains(userId)) return true;

            // Percentage rollout (consistent hashing)
            int hash = Math.abs((name + userId).hashCode()) % 100;
            return hash < flag.rolloutPercentage();
        }
    }

    static void featureFlagsDemo() {
        System.out.println("\n=== 4. Feature Flags ===\n");

        System.out.println("""
              FEATURE FLAG STRATEJİLERİ:
              ┌──────────────────────┬──────────────────────────────────────┐
              │ Boolean Toggle       │ On/Off switch                       │
              │ Percentage Rollout   │ %10 → %25 → %50 → %100 kademeli    │
              │ User Targeting       │ Belirli kullanıcılara aç            │
              │ A/B Experiment       │ Metrik bazlı karşılaştırma          │
              │ Kill Switch          │ Acil durumda feature kapat          │
              └──────────────────────┴──────────────────────────────────────┘
              """);

        FeatureFlagService featureFlags = new FeatureFlagService();
        featureFlags.register("new-checkout", true, 30, "beta-user");
        featureFlags.register("dark-mode", true, 100);
        featureFlags.register("ai-recommendations", false, 0);

        System.out.println("  Feature: new-checkout");
        System.out.println("  ├── beta-user: " + featureFlags.isEnabled("new-checkout", "beta-user")); // true (whitelist)
        System.out.println("  ├── user-123:  " + featureFlags.isEnabled("new-checkout", "user-123"));   // 30% chance
        System.out.println("  └── user-456:  " + featureFlags.isEnabled("new-checkout", "user-456"));

        System.out.println("  dark-mode:     " + featureFlags.isEnabled("dark-mode", "any-user"));       // 100%
        System.out.println("  ai-recommend:  " + featureFlags.isEnabled("ai-recommendations", "any"));   // disabled
    }

    // ========================================================================
    // 5. GRACEFUL DEGRADATION
    // ========================================================================
    static void gracefulDegradation() {
        System.out.println("\n=== 5. Graceful Degradation ===\n");

        System.out.println("""
              GRACEFUL DEGRADATION PATTERNLERİ:
              
              1. FALLBACK:
              try {
                  return recommendationService.getPersonalized(userId);
              } catch (ServiceException e) {
                  return getPopularItems();  // Fallback to generic
              }
              
              2. CIRCUIT BREAKER STATE'LERİ:
              ┌────────┐ failures > threshold ┌────────┐
              │ CLOSED │ ──────────────────→  │ OPEN   │
              │ (OK)   │                      │(FAIL)  │
              └────────┘                      └───┬────┘
                   ↑                              │ timeout
                   │ success                      ↓
              ┌────┴───┐                     ┌─────────┐
              │ CLOSED │ ←──────────────── │HALF-OPEN│
              └────────┘                     └─────────┘
              
              3. BULKHEAD:
              → Farklı servisler için ayrı thread pool
              → Bir servis çökünce diğerleri etkilenmez
              
              4. LOAD SHEDDING:
              → Aşırı yük altında düşük öncelikli istekleri reddet
              → 503 Service Unavailable + Retry-After header
              
              5. TIMEOUT + FALLBACK CHAIN:
              Primary DB (100ms timeout)
              → Replica DB (200ms timeout)
              → Cache (50ms timeout)
              → Default value
              """);

        // Fallback chain demo
        System.out.println("  Fallback Chain Demo:");
        String result = tryWithFallback(
                () -> { throw new RuntimeException("Primary DB down"); },
                () -> { throw new RuntimeException("Replica DB down"); },
                () -> "Cached result",
                () -> "Default value"
        );
        System.out.println("  Result: " + result);
    }

    @SafeVarargs
    static <T> T tryWithFallback(Supplier<T>... suppliers) {
        for (int i = 0; i < suppliers.length; i++) {
            try {
                T result = suppliers[i].get();
                System.out.println("    ✅ Level " + (i + 1) + " succeeded");
                return result;
            } catch (Exception e) {
                System.out.println("    ❌ Level " + (i + 1) + " failed: " + e.getMessage());
            }
        }
        throw new RuntimeException("All fallbacks failed");
    }

    // ========================================================================
    // 6. DEAD LETTER QUEUE
    // ========================================================================
    static void deadLetterQueue() {
        System.out.println("\n=== 6. Dead Letter Queue (DLQ) ===\n");

        System.out.println("""
              DLQ PATTERN:
              ┌──────────┐     ┌──────────────┐     ┌──────────────┐
              │ Producer │ ──→ │ Main Queue   │ ──→ │ Consumer     │
              └──────────┘     └──────┬───────┘     └──────┬───────┘
                                      │                     │
                                      │ max retries         │ process fail
                                      │ exceeded            │ (3 times)
                                      ↓                     │
                               ┌──────────────┐             │
                               │ Dead Letter  │ ←───────────┘
                               │ Queue (DLQ)  │
                               └──────┬───────┘
                                      │
                                      ↓
                               ┌──────────────┐
                               │ DLQ Consumer │
                               │ (alert, log, │
                               │  manual fix) │
                               └──────────────┘
              
              DLQ BEST PRACTICES:
              ✅ Max retry count belirle (genellikle 3-5)
              ✅ DLQ'yu monitor et ve alert kur
              ✅ Original message + error info sakla
              ✅ DLQ'dan tekrar main queue'ya gönderme mekanizması
              ✅ Poison message'ları tespit et
              ❌ DLQ'yu ignore etme → veri kaybı!
              """);

        // DLQ Simulation
        Queue<String> mainQueue = new LinkedList<>(List.of("msg-1", "msg-2-poison", "msg-3"));
        Queue<String> dlq = new LinkedList<>();
        int maxRetries = 3;

        System.out.println("  Processing messages:");
        while (!mainQueue.isEmpty()) {
            String msg = mainQueue.poll();
            boolean processed = false;

            for (int attempt = 1; attempt <= maxRetries; attempt++) {
                try {
                    if (msg.contains("poison")) throw new RuntimeException("Cannot process");
                    System.out.println("  ✅ " + msg + " processed");
                    processed = true;
                    break;
                } catch (Exception e) {
                    if (attempt == maxRetries) {
                        dlq.add(msg);
                        System.out.println("  ❌ " + msg + " → DLQ (after " + maxRetries + " retries)");
                    }
                }
            }
        }
        System.out.println("  DLQ contents: " + dlq);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   REAL-WORLD PROBLEM SOLVING PATTERNS               ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        rateLimitingDemo();
        idempotencyDemo();
        retryPatternDemo();
        featureFlagsDemo();
        gracefulDegradation();
        deadLetterQueue();
    }
}

