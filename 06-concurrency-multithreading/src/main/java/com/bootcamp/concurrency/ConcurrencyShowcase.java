package com.bootcamp.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.*;
import java.time.Duration;
import java.time.Instant;

/**
 * ============================================================================
 * CONCURRENCY & MULTITHREADING - Senior Developer Bootcamp
 * ============================================================================
 *
 * Senior developer için kritik concurrency konuları:
 *
 * 1. THREAD BASICS         - Thread oluşturma, lifecycle
 * 2. EXECUTORS              - Thread pool yönetimi
 * 3. COMPLETABLE FUTURE     - Asenkron programlama
 * 4. SYNCHRONIZATION        - synchronized, Lock, ReadWriteLock
 * 5. ATOMIC VARIABLES       - Lock-free thread safety
 * 6. CONCURRENT COLLECTIONS - Thread-safe koleksiyonlar
 * 7. PRODUCER-CONSUMER      - BlockingQueue pattern
 * 8. VIRTUAL THREADS        - Java 21+ Project Loom
 * 9. COMMON PITFALLS        - Deadlock, Race Condition, Starvation
 * ============================================================================
 */
public class ConcurrencyShowcase {

    // ========================================================================
    // 1. THREAD BASICS
    // ========================================================================
    static void threadBasics() throws InterruptedException {
        System.out.println("--- 1. Thread Basics ---");

        // Runnable (tercih edilen yol)
        Thread t1 = Thread.ofPlatform()
                .name("worker-1")
                .start(() -> {
                    System.out.println("  Thread: " + Thread.currentThread().getName());
                });

        // Callable (dönüş değeri olan)
        FutureTask<String> futureTask = new FutureTask<>(() -> {
            Thread.sleep(100);
            return "Callable result";
        });
        new Thread(futureTask, "callable-thread").start();

        t1.join();
        try {
            System.out.println("  Callable: " + futureTask.get());
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
    }

    // ========================================================================
    // 2. EXECUTOR SERVICE - Thread Pool Management
    // ========================================================================
    static void executorDemo() throws Exception {
        System.out.println("\n--- 2. Executor Service ---");

        // Fixed Thread Pool - CPU-bound görevler için
        // Thread sayısı = CPU core sayısı kadar olmalı
        ExecutorService fixedPool = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors()
        );

        // Cached Thread Pool - I/O bound görevler için
        // İhtiyaç kadar thread oluşturur, boş thread'leri 60sn sonra kapatır
        ExecutorService cachedPool = Executors.newCachedThreadPool();

        // Scheduled Thread Pool - Zamanlanmış görevler
        ScheduledExecutorService scheduledPool = Executors.newScheduledThreadPool(2);

        // Görev gönderme
        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            final int taskId = i;
            futures.add(fixedPool.submit(() -> {
                Thread.sleep(50);
                return "Task-" + taskId + " completed by " + Thread.currentThread().getName();
            }));
        }

        // Sonuçları topla
        for (Future<String> f : futures) {
            System.out.println("  " + f.get());
        }

        // Graceful shutdown (çok önemli!)
        fixedPool.shutdown();
        cachedPool.shutdown();
        scheduledPool.shutdown();

        if (!fixedPool.awaitTermination(5, TimeUnit.SECONDS)) {
            fixedPool.shutdownNow(); // Force shutdown
        }
    }

    // ========================================================================
    // 3. COMPLETABLE FUTURE - Modern Asenkron Programlama
    // ========================================================================
    static void completableFutureDemo() throws Exception {
        System.out.println("\n--- 3. CompletableFuture ---");

        // Basit async işlem
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            sleep(100);
            return "User data";
        });

        // Zincir: thenApply (map), thenAccept (forEach), thenRun (execute)
        CompletableFuture<String> pipeline = CompletableFuture
                .supplyAsync(() -> fetchUserFromDB("user-1"))
                .thenApply(user -> enrichWithPreferences(user))
                .thenApply(user -> formatResponse(user))
                .exceptionally(ex -> "Error: " + ex.getMessage());

        System.out.println("  Pipeline result: " + pipeline.get());

        // Birden fazla async işlemi paralel çalıştırma
        CompletableFuture<String> userFuture = CompletableFuture.supplyAsync(
                () -> fetchUserFromDB("user-1"));
        CompletableFuture<String> orderFuture = CompletableFuture.supplyAsync(
                () -> fetchOrdersFromDB("user-1"));
        CompletableFuture<String> reviewFuture = CompletableFuture.supplyAsync(
                () -> fetchReviewsFromDB("user-1"));

        // Hepsini bekle
        CompletableFuture<Void> allOf = CompletableFuture.allOf(userFuture, orderFuture, reviewFuture);
        allOf.join();

        System.out.println("  Parallel results: " + userFuture.get() + ", "
                + orderFuture.get() + ", " + reviewFuture.get());

        // İlk tamamlananı al
        CompletableFuture<Object> anyOf = CompletableFuture.anyOf(
                CompletableFuture.supplyAsync(() -> { sleep(200); return "Slow"; }),
                CompletableFuture.supplyAsync(() -> { sleep(50); return "Fast"; })
        );
        System.out.println("  First completed: " + anyOf.get());

        // Timeout ile (Java 9+)
        CompletableFuture<String> withTimeout = CompletableFuture
                .supplyAsync(() -> { sleep(100); return "OK"; })
                .orTimeout(2, TimeUnit.SECONDS);
        System.out.println("  With timeout: " + withTimeout.get());
    }

    // Helper methods for CompletableFuture demo
    static String fetchUserFromDB(String userId) { sleep(50); return "User(" + userId + ")"; }
    static String fetchOrdersFromDB(String userId) { sleep(80); return "Orders(3)"; }
    static String fetchReviewsFromDB(String userId) { sleep(60); return "Reviews(5)"; }
    static String enrichWithPreferences(String user) { return user + "+prefs"; }
    static String formatResponse(String user) { return "{\"data\":\"" + user + "\"}"; }

    // ========================================================================
    // 4. SYNCHRONIZATION
    // ========================================================================
    static void synchronizationDemo() throws InterruptedException {
        System.out.println("\n--- 4. Synchronization ---");

        // ❌ Race Condition: synchronized olmadan
        class UnsafeCounter {
            int count = 0;
            void increment() { count++; } // NOT THREAD-SAFE!
        }

        // ✅ synchronized ile thread-safe
        class SafeCounter {
            private int count = 0;
            synchronized void increment() { count++; }
            synchronized int getCount() { return count; }
        }

        // ✅ ReentrantLock - Daha esnek kilit mekanizması
        class LockCounter {
            private int count = 0;
            private final ReentrantLock lock = new ReentrantLock();

            void increment() {
                lock.lock();
                try {
                    count++;
                } finally {
                    lock.unlock(); // Her zaman finally'de unlock!
                }
            }

            int getCount() {
                lock.lock();
                try { return count; }
                finally { lock.unlock(); }
            }
        }

        // ✅ ReadWriteLock - Çok okunan, az yazılan veriler için
        class ReadWriteCache<K, V> {
            private final Map<K, V> cache = new HashMap<>();
            private final ReadWriteLock rwLock = new ReentrantReadWriteLock();

            V get(K key) {
                rwLock.readLock().lock(); // Birden fazla reader aynı anda okuyabilir
                try { return cache.get(key); }
                finally { rwLock.readLock().unlock(); }
            }

            void put(K key, V value) {
                rwLock.writeLock().lock(); // Writer exclusive erişim alır
                try { cache.put(key, value); }
                finally { rwLock.writeLock().unlock(); }
            }
        }

        // Test
        SafeCounter counter = new SafeCounter();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < 1000; j++) counter.increment();
            });
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) t.join();
        System.out.println("  SafeCounter (expected 10000): " + counter.getCount());
    }

    // ========================================================================
    // 5. ATOMIC VARIABLES - Lock-Free Thread Safety
    // ========================================================================
    static void atomicDemo() throws InterruptedException {
        System.out.println("\n--- 5. Atomic Variables ---");

        // AtomicInteger: CAS (Compare-And-Swap) ile thread-safe
        AtomicInteger atomicCounter = new AtomicInteger(0);
        AtomicLong atomicLong = new AtomicLong(0);
        AtomicReference<String> atomicRef = new AtomicReference<>("initial");

        // LongAdder: High-contention counter için AtomicLong'dan daha performanslı
        LongAdder longAdder = new LongAdder();

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    atomicCounter.incrementAndGet();
                    longAdder.increment();
                }
            });
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) t.join();

        System.out.println("  AtomicInteger: " + atomicCounter.get());
        System.out.println("  LongAdder: " + longAdder.sum());

        // CAS operation
        atomicRef.compareAndSet("initial", "updated");
        System.out.println("  AtomicReference: " + atomicRef.get());

        // AtomicInteger - updateAndGet
        AtomicInteger maxTracker = new AtomicInteger(0);
        maxTracker.updateAndGet(current -> Math.max(current, 42));
        System.out.println("  UpdateAndGet max: " + maxTracker.get());
    }

    // ========================================================================
    // 6. PRODUCER-CONSUMER PATTERN
    // ========================================================================
    static void producerConsumerDemo() throws InterruptedException {
        System.out.println("\n--- 6. Producer-Consumer ---");

        BlockingQueue<String> queue = new LinkedBlockingQueue<>(5); // Bounded queue

        // Producer
        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    String item = "Item-" + i;
                    queue.put(item); // Blocks if queue is full
                    System.out.println("  Produced: " + item);
                }
                queue.put("DONE"); // Poison pill
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "producer");

        // Consumer
        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    String item = queue.take(); // Blocks if queue is empty
                    if ("DONE".equals(item)) break;
                    System.out.println("  Consumed: " + item);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
    }

    // ========================================================================
    // 7. VIRTUAL THREADS (Java 21+ - Project Loom)
    // ========================================================================
    static void virtualThreadsDemo() throws Exception {
        System.out.println("\n--- 7. Virtual Threads (Java 21+) ---");

        // Virtual Thread oluşturma
        Thread vThread = Thread.ofVirtual()
                .name("virtual-1")
                .start(() -> {
                    System.out.println("  Virtual thread: " + Thread.currentThread());
                    System.out.println("  Is virtual: " + Thread.currentThread().isVirtual());
                });
        vThread.join();

        // Virtual thread executor - I/O bound görevler için mükemmel
        Instant start = Instant.now();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < 100; i++) {
                final int taskId = i;
                futures.add(executor.submit(() -> {
                    Thread.sleep(100); // Simulate I/O
                    return "VT-" + taskId;
                }));
            }
            // 100 görev, 100ms'lik I/O → Virtual threads ile ~100ms toplam
            for (Future<String> f : futures) {
                f.get();
            }
        }
        Duration elapsed = Duration.between(start, Instant.now());
        System.out.println("  100 virtual threads (100ms each) completed in: " + elapsed.toMillis() + "ms");

        // Structured Concurrency (Preview - Java 21+)
        // Virtual thread'lerle birlikte kullanılan yapılandırılmış eşzamanlılık
        System.out.println("  Virtual threads are ideal for I/O-bound workloads!");
    }

    // ========================================================================
    // 8. COMMON PITFALLS
    // ========================================================================
    static void commonPitfalls() {
        System.out.println("\n--- 8. Common Concurrency Pitfalls ---");

        System.out.println("""
              ┌───────────────────────────────────────────────────────────────────────┐
              │ Sorun              │ Açıklama                  │ Çözüm               │
              ├───────────────────────────────────────────────────────────────────────┤
              │ Race Condition     │ Paylaşılan veriye eşzamanlı│ sync/atomic/lock    │
              │                    │ erişim, tutarsız sonuç     │                     │
              ├───────────────────────────────────────────────────────────────────────┤
              │ Deadlock           │ İki thread birbirini bekler│ Lock ordering,      │
              │                    │                            │ tryLock, timeout    │
              ├───────────────────────────────────────────────────────────────────────┤
              │ Starvation         │ Bir thread hiç çalışamaz   │ Fair locks,         │
              │                    │                            │ priority adjustment │
              ├───────────────────────────────────────────────────────────────────────┤
              │ Livelock           │ Thread'ler sürekli durum   │ Random backoff      │
              │                    │ değiştirip ilerleme yok    │                     │
              ├───────────────────────────────────────────────────────────────────────┤
              │ Memory Visibility  │ Thread değişikliği görmez  │ volatile, happens-  │
              │                    │                            │ before ilişkisi     │
              └───────────────────────────────────────────────────────────────────────┘
              
              BEST PRACTICES:
              1. Immutable nesneler kullan (thread-safe by default)
              2. Shared mutable state'den kaçın
              3. java.util.concurrent kütüphanesini tercih et
              4. Lock'ları mümkün olduğunca kısa tut
              5. Thread pool'ları shutdown() ile kapat
              6. Virtual threads I/O-bound, Platform threads CPU-bound için
              7. synchronized yerine ReentrantLock (daha esnek)
              8. AtomicInteger/LongAdder basit counter'lar için
              """);
    }

    // ========================================================================
    // HELPER
    // ========================================================================
    static void sleep(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) throws Exception {
        System.out.println("=== Concurrency & Multithreading Demo ===\n");

        threadBasics();
        executorDemo();
        completableFutureDemo();
        synchronizationDemo();
        atomicDemo();
        producerConsumerDemo();
        virtualThreadsDemo();
        commonPitfalls();
    }
}

