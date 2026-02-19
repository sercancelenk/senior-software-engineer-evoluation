package com.bootcamp.performance;

import java.util.*;
import java.util.stream.*;
import java.time.*;

/**
 * ============================================================================
 * PERFORMANCE TUNING - Senior Developer Bootcamp
 * ============================================================================
 *
 * 1. JVM TUNING
 * ==============
 * Heap Sizing:
 * -Xms512m -Xmx2g           → Initial/Max heap
 * -XX:MaxRAMPercentage=75.0  → Container-aware (K8s)
 *
 * GC Selection:
 * -XX:+UseG1GC              → G1 (default Java 9+, balanced)
 * -XX:+UseZGC               → ZGC (low latency, < 10ms pause)
 * -XX:+UseShenandoahGC      → Shenandoah (low latency)
 *
 * GC Tuning:
 * -XX:MaxGCPauseMillis=200  → Target pause time
 * -XX:G1HeapRegionSize=16m  → Region size
 * -Xlog:gc*:file=gc.log     → GC logging
 *
 * Monitoring:
 * jstat -gc PID 1000         → GC statistics
 * jmap -heap PID             → Heap summary
 * jstack PID                 → Thread dump
 * async-profiler / JFR       → Profiling
 *
 * 2. COMMON PERFORMANCE ANTI-PATTERNS
 * =====================================
 *
 * ❌ String concatenation in loop → StringBuilder kullan
 * ❌ N+1 query problem → JOIN/Fetch Join kullan
 * ❌ Unnecessary object creation → Object pooling/caching
 * ❌ Blocking I/O in async code → Non-blocking I/O
 * ❌ Unindexed queries → EXPLAIN ANALYZE, index ekle
 * ❌ Memory leaks → WeakReference, proper lifecycle
 * ❌ Thread contention → Lock-free structures, CAS
 * ❌ Large payload responses → Pagination, field selection
 * ❌ Synchronous external calls → Async/parallel calls
 * ❌ Missing connection pooling → HikariCP, lettuce
 * ============================================================================
 */
public class PerformanceTuningShowcase {

    // ========================================================================
    // 1. STRING PERFORMANCE
    // ========================================================================
    static void stringPerformance() {
        System.out.println("--- 1. String Performance ---");

        int iterations = 100_000;

        // ❌ String concatenation (O(n²))
        long start = System.nanoTime();
        String result1 = "";
        for (int i = 0; i < iterations; i++) {
            result1 += "a"; // Her iterasyonda yeni String oluşturur!
        }
        long concatTime = (System.nanoTime() - start) / 1_000_000;

        // ✅ StringBuilder (O(n))
        start = System.nanoTime();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < iterations; i++) {
            sb.append("a");
        }
        String result2 = sb.toString();
        long builderTime = (System.nanoTime() - start) / 1_000_000;

        System.out.println("  String concat: " + concatTime + "ms");
        System.out.println("  StringBuilder: " + builderTime + "ms");
        System.out.println("  Speedup: " + (concatTime / Math.max(1, builderTime)) + "x faster");
    }

    // ========================================================================
    // 2. COLLECTION PERFORMANCE
    // ========================================================================
    static void collectionPerformance() {
        System.out.println("\n--- 2. Collection Performance ---");

        int size = 1_000_000;
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        // ArrayList vs LinkedList - Random access
        for (int i = 0; i < size; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }

        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            arrayList.get(size / 2);
        }
        long arrayTime = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            linkedList.get(size / 2);
        }
        long linkedTime = System.nanoTime() - start;

        System.out.println("  ArrayList get(mid): " + arrayTime / 1000 + "µs");
        System.out.println("  LinkedList get(mid): " + linkedTime / 1000 + "µs");

        // HashMap vs TreeMap
        Map<Integer, String> hashMap = new HashMap<>();
        Map<Integer, String> treeMap = new TreeMap<>();

        start = System.nanoTime();
        for (int i = 0; i < 100_000; i++) hashMap.put(i, "v" + i);
        long hashMapTime = (System.nanoTime() - start) / 1_000_000;

        start = System.nanoTime();
        for (int i = 0; i < 100_000; i++) treeMap.put(i, "v" + i);
        long treeMapTime = (System.nanoTime() - start) / 1_000_000;

        System.out.println("  HashMap put 100K: " + hashMapTime + "ms");
        System.out.println("  TreeMap put 100K: " + treeMapTime + "ms");

        // Pre-size collections
        System.out.println("  ✅ Tip: new ArrayList<>(expectedSize) ile pre-size et");
    }

    // ========================================================================
    // 3. STREAM vs LOOP PERFORMANCE
    // ========================================================================
    static void streamVsLoop() {
        System.out.println("\n--- 3. Stream vs Loop ---");

        List<Integer> data = IntStream.rangeClosed(1, 1_000_000).boxed().collect(Collectors.toList());

        // Traditional loop
        long start = System.nanoTime();
        long sum1 = 0;
        for (int n : data) {
            if (n % 2 == 0) sum1 += n * n;
        }
        long loopTime = (System.nanoTime() - start) / 1_000_000;

        // Sequential stream
        start = System.nanoTime();
        long sum2 = data.stream()
                .filter(n -> n % 2 == 0)
                .mapToLong(n -> (long) n * n)
                .sum();
        long streamTime = (System.nanoTime() - start) / 1_000_000;

        // Parallel stream
        start = System.nanoTime();
        long sum3 = data.parallelStream()
                .filter(n -> n % 2 == 0)
                .mapToLong(n -> (long) n * n)
                .sum();
        long parallelTime = (System.nanoTime() - start) / 1_000_000;

        System.out.println("  Loop: " + loopTime + "ms (sum=" + sum1 + ")");
        System.out.println("  Stream: " + streamTime + "ms (sum=" + sum2 + ")");
        System.out.println("  Parallel: " + parallelTime + "ms (sum=" + sum3 + ")");
        System.out.println("  ✅ Tip: parallelStream sadece büyük veri + CPU-bound işlerde kullan");
    }

    // ========================================================================
    // 4. MEMORY-EFFICIENT PATTERNS
    // ========================================================================
    static void memoryEfficiency() {
        System.out.println("\n--- 4. Memory Efficiency ---");

        // ❌ Autoboxing overhead
        // Integer 16 bytes vs int 4 bytes
        System.out.println("  int: 4 bytes, Integer: ~16 bytes (4x overhead)");

        // ✅ Use primitive arrays/streams when possible
        int[] primitiveArray = new int[1000]; // ~4KB
        Integer[] boxedArray = new Integer[1000]; // ~16KB + overhead

        // ✅ Interning / Caching
        System.out.println("  String.intern() ile aynı string'i paylaş");
        System.out.println("  Integer cache: -128 to 127 otomatik cache");

        // ✅ Lazy initialization
        System.out.println("  Heavy nesneleri lazy init et (Supplier<T>)");

        // ✅ Weak references for caches
        System.out.println("  WeakHashMap: GC'nin temizleyebildiği cache");
    }

    // ========================================================================
    // 5. PROFILING & BENCHMARKING
    // ========================================================================
    static void profilingGuide() {
        System.out.println("\n--- 5. Profiling & Benchmarking Guide ---");
        System.out.println("""
              PROFILING ARAÇLARI:
              ┌──────────────────┬──────────────────────────────────────┐
              │ JFR              │ Java Flight Recorder (production OK) │
              │ async-profiler   │ Low-overhead CPU/allocation profiler │
              │ VisualVM         │ GUI-based profiling                  │
              │ JMH              │ Micro-benchmark framework            │
              │ Arthas           │ Online Java diagnostic tool          │
              └──────────────────┴──────────────────────────────────────┘
              
              JMH BENCHMARK ÖRNEĞİ:
              @BenchmarkMode(Mode.AverageTime)
              @OutputTimeUnit(TimeUnit.NANOSECONDS)
              @State(Scope.Thread)
              public class MyBenchmark {
                  @Benchmark
                  public void testHashMapGet(Blackhole bh) {
                      bh.consume(map.get("key"));
                  }
              }
              
              PERFORMANCE CHECKLIST:
              ✅ Database: EXPLAIN ANALYZE, index optimization
              ✅ JVM: GC tuning, heap sizing
              ✅ Network: Connection pooling, compression
              ✅ Caching: Local + distributed cache
              ✅ Async: Non-blocking I/O, CompletableFuture
              ✅ Batch: Batch DB operations, bulk API
              ✅ CDN: Static asset caching
              ✅ Monitoring: p50/p95/p99 latency tracking
              ✅ Load testing: Gatling, JMeter, k6
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Performance Tuning Demo ===\n");

        stringPerformance();
        collectionPerformance();
        streamVsLoop();
        memoryEfficiency();
        profilingGuide();
    }
}

