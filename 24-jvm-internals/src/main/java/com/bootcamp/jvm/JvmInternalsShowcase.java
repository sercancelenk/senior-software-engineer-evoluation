package com.bootcamp.jvm;

import java.lang.management.*;
import java.lang.ref.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * ============================================================================
 * JVM INTERNALS & DEEP DIVE - Senior Developer Bootcamp
 * ============================================================================
 *
 * Senior Java developer'ın JVM'i derinlemesine anlaması gerekir.
 * Bu modül production sorunlarını teşhis etme yeteneği kazandırır.
 *
 * İÇİNDEKİLER:
 * 1. JVM Memory Architecture (Heap, Stack, Metaspace)
 * 2. Garbage Collection (G1, ZGC, Shenandoah)
 * 3. Class Loading Mechanism
 * 4. JIT Compilation & Optimization
 * 5. Java Memory Model (JMM) & Happens-Before
 * 6. Reference Types (Strong, Soft, Weak, Phantom)
 * 7. Escape Analysis & Scalar Replacement
 * 8. Thread Model & Virtual Threads (Java 21)
 * 9. JVM Monitoring & Diagnostics
 * ============================================================================
 */
public class JvmInternalsShowcase {

    // ========================================================================
    // 1. JVM MEMORY ARCHITECTURE
    // ========================================================================
    static void memoryArchitecture() {
        System.out.println("=== 1. JVM Memory Architecture ===\n");

        System.out.println("""
              JVM MEMORY LAYOUT:
              ┌──────────────────────────────────────────────────────────────┐
              │                        JVM PROCESS                          │
              ├──────────────────────────────────────────────────────────────┤
              │  HEAP (Runtime Data)                                        │
              │  ┌──────────────────┬───────────────────────────────────┐   │
              │  │   Young Gen      │        Old Generation             │   │
              │  │  ┌─────┬───────┐ │  (Tenured Space)                  │   │
              │  │  │Eden │S0 │S1 │ │  Long-lived objects               │   │
              │  │  └─────┴───────┘ │                                   │   │
              │  └──────────────────┴───────────────────────────────────┘   │
              │                                                             │
              │  NON-HEAP                                                   │
              │  ┌──────────────┬──────────────┬─────────────────────────┐  │
              │  │ Metaspace    │ Code Cache   │ Thread Stacks           │  │
              │  │ (Class meta) │ (JIT code)   │ (per-thread stack)      │  │
              │  └──────────────┴──────────────┴─────────────────────────┘  │
              │                                                             │
              │  DIRECT MEMORY (NIO Buffers, off-heap)                      │
              └──────────────────────────────────────────────────────────────┘
              
              KEY AREAS:
              • Eden Space: Yeni nesneler burada oluşturulur
              • Survivor (S0/S1): Minor GC'den sağ kalanlar
              • Old Gen: Uzun yaşayan nesneler (promosyon sonrası)
              • Metaspace: Class metadata (Java 8+ PermGen yerine)
              • Code Cache: JIT derlenmiş native code
              • Thread Stack: Her thread'in kendi stack'i (-Xss ile ayarlanır)
              """);

        // Runtime memory bilgileri
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory() / (1024 * 1024);
        long totalMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory = runtime.freeMemory() / (1024 * 1024);
        long usedMemory = totalMemory - freeMemory;

        System.out.println("  Canlı JVM Memory Durumu:");
        System.out.println("  ├── Max Heap (-Xmx):  " + maxMemory + " MB");
        System.out.println("  ├── Total Allocated:  " + totalMemory + " MB");
        System.out.println("  ├── Used:             " + usedMemory + " MB");
        System.out.println("  └── Free:             " + freeMemory + " MB");

        // Memory pool details via MXBeans
        System.out.println("\n  Memory Pool Details:");
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            MemoryUsage usage = pool.getUsage();
            System.out.printf("  ├── %-30s %s  used=%dKB, max=%dKB%n",
                    pool.getName(), pool.getType(),
                    usage.getUsed() / 1024,
                    usage.getMax() > 0 ? usage.getMax() / 1024 : -1);
        }
    }

    // ========================================================================
    // 2. GARBAGE COLLECTION DEEP DIVE
    // ========================================================================
    static void garbageCollectionDeepDive() {
        System.out.println("\n=== 2. Garbage Collection Deep Dive ===\n");

        System.out.println("""
              GC ALGORİTMALARI:
              ┌──────────────────┬────────────┬───────────┬──────────────────────────┐
              │ GC               │ Pause      │ Throughput│ Kullanım Alanı           │
              ├──────────────────┼────────────┼───────────┼──────────────────────────┤
              │ Serial           │ Yüksek     │ İyi       │ Küçük heap, tek CPU      │
              │ Parallel         │ Orta       │ Çok iyi   │ Batch processing         │
              │ G1 (default)     │ Ayarlanır  │ İyi       │ Genel amaçlı (6GB+)     │
              │ ZGC              │ <1ms       │ İyi       │ Düşük latency (<16TB)    │
              │ Shenandoah       │ <10ms      │ İyi       │ Düşük latency            │
              └──────────────────┴────────────┴───────────┴──────────────────────────┘
              
              G1 GC DETAY:
              ┌────────────────────────────────────────┐
              │ Heap = Region'lara bölünmüş (1-32MB)   │
              │ ┌──┬──┬──┬──┬──┬──┬──┬──┬──┬──┬──┬──┐  │
              │ │E │E │S │  │O │O │O │H │  │E │O │  │  │
              │ └──┴──┴──┴──┴──┴──┴──┴──┴──┴──┴──┴──┘  │
              │ E=Eden  S=Survivor  O=Old  H=Humongous  │
              │                                         │
              │ Minor GC: Sadece Young region'lar       │
              │ Mixed GC: Young + bazı Old region'lar   │
              │ Full GC:  Tüm heap (kaçınılmalı!)       │
              └────────────────────────────────────────┘
              
              TUNING PARAMETRELERI:
              -XX:+UseG1GC                    → G1 GC seç
              -XX:MaxGCPauseMillis=200        → Hedef pause süresi
              -XX:G1HeapRegionSize=16m        → Region boyutu
              -XX:InitiatingHeapOccupancyPercent=45  → Mixed GC başlatma eşiği
              -XX:G1ReservePercent=10         → Promosyon için ayrılan alan
              -Xlog:gc*:file=gc.log:time      → GC loglama
              
              ZGC (Java 21+ production-ready):
              -XX:+UseZGC -XX:+ZGenerational  → Generational ZGC
              → Sub-millisecond pauses, heap boyutundan bağımsız!
              """);

        // GC bilgileri
        System.out.println("  Mevcut GC Bilgileri:");
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.printf("  ├── %-25s collections=%d, time=%dms%n",
                    gc.getName(), gc.getCollectionCount(), gc.getCollectionTime());
        }
    }

    // ========================================================================
    // 3. CLASS LOADING MECHANISM
    // ========================================================================
    static void classLoadingMechanism() {
        System.out.println("\n=== 3. Class Loading Mechanism ===\n");

        System.out.println("""
              CLASS LOADER HİYERARŞİSİ:
              ┌─────────────────────────────┐
              │   Bootstrap ClassLoader      │  → java.lang.*, java.util.*
              │   (JVM native, C++)          │  → rt.jar / jrt:/ (Java 9+)
              └──────────┬──────────────────┘
                         │ parent delegation
              ┌──────────▼──────────────────┐
              │   Platform ClassLoader       │  → javax.*, extension classes
              │   (ext in Java 8)            │
              └──────────┬──────────────────┘
                         │ parent delegation
              ┌──────────▼──────────────────┐
              │   Application ClassLoader    │  → Classpath'teki sınıflar
              │   (System ClassLoader)       │  → Sizin kodunuz!
              └──────────┬──────────────────┘
                         │
              ┌──────────▼──────────────────┐
              │   Custom ClassLoader         │  → Plugin systems
              │   (URLClassLoader, etc.)     │  → Hot-reload
              └─────────────────────────────┘
              
              CLASS LOADING SÜRECİ:
              1. Loading     → .class dosyasını bul ve oku
              2. Linking
                 a. Verify   → Bytecode doğrulama
                 b. Prepare  → Static alanlar için bellek ayır
                 c. Resolve  → Symbolic reference → direct reference
              3. Initializing → Static blokları ve alanları çalıştır
              
              PARENT DELEGATION MODEL:
              → Bir sınıf yüklenirken önce parent'a sor
              → Parent bulamazsa kendisi yükle
              → Bu sayede core sınıflar override edilemez (güvenlik)
              """);

        // Class loading demo
        ClassLoader cl = JvmInternalsShowcase.class.getClassLoader();
        System.out.println("  Class Loader Chain:");
        while (cl != null) {
            System.out.println("  ├── " + cl.getClass().getName());
            cl = cl.getParent();
        }
        System.out.println("  └── Bootstrap ClassLoader (null - native)");

        // Loaded class count
        ClassLoadingMXBean classLoading = ManagementFactory.getClassLoadingMXBean();
        System.out.println("\n  Loaded classes: " + classLoading.getLoadedClassCount());
        System.out.println("  Total loaded:   " + classLoading.getTotalLoadedClassCount());
        System.out.println("  Unloaded:       " + classLoading.getUnloadedClassCount());
    }

    // ========================================================================
    // 4. JIT COMPILATION & OPTIMIZATION
    // ========================================================================
    static void jitCompilation() {
        System.out.println("\n=== 4. JIT Compilation & Optimization ===\n");

        System.out.println("""
              JIT DERLEME SÜRECİ:
              ┌───────────┐    ┌────────────┐    ┌───────────────┐
              │ Bytecode  │ →  │ Interpreter│ →  │ JIT Compiler  │
              │ (.class)  │    │ (yavaş)    │    │ (native code) │
              └───────────┘    └────────────┘    └───────────────┘
                                     ↓                    ↓
                               İlk çalıştırma      Sık çağrılan metotlar
                               (warm-up dönemi)    (hot methods)
              
              TIERED COMPILATION (Katmanlı Derleme):
              ┌──────────┬────────────────────────────────────────┐
              │ Level 0  │ Interpreter (profiling yok)            │
              │ Level 1  │ C1 simple (basit optimizasyon)         │
              │ Level 2  │ C1 limited profiling                   │
              │ Level 3  │ C1 full profiling (invocation counter) │
              │ Level 4  │ C2 full optimization (en hızlı)        │
              └──────────┴────────────────────────────────────────┘
              
              JIT OPTİMİZASYONLARI:
              • Method Inlining     → Küçük metotları çağırana göm
              • Loop Unrolling      → Döngü iterasyonlarını aç
              • Dead Code Elim.     → Kullanılmayan kodu kaldır
              • Escape Analysis     → Heap yerine stack allocation
              • Lock Elision        → Gereksiz lock'ları kaldır
              • Lock Coarsening     → Yakın lock'ları birleştir
              • Null Check Elim.    → Gereksiz null kontrollerini kaldır
              • Range Check Elim.   → Array sınır kontrollerini kaldır
              • Devirtualization    → Virtual call → direct call
              
              PARAMETRELER:
              -XX:+PrintCompilation              → Derlenen metotları göster
              -XX:CompileThreshold=10000         → Derleme eşiği (çağrı sayısı)
              -XX:+UnlockDiagnosticVMOptions     → Teşhis seçeneklerini aç
              -XX:+PrintInlining                 → Inline kararlarını göster
              """);

        // JIT warm-up demo
        System.out.println("  JIT Warm-Up Demo:");
        int[] testData = new int[10_000];
        Random rand = new Random();
        for (int i = 0; i < testData.length; i++) testData[i] = rand.nextInt();

        // Cold run
        long start = System.nanoTime();
        long sum = sumArray(testData);
        long coldTime = System.nanoTime() - start;

        // Warm-up
        for (int i = 0; i < 10_000; i++) sumArray(testData);

        // Hot run (JIT compiled)
        start = System.nanoTime();
        sum = sumArray(testData);
        long hotTime = System.nanoTime() - start;

        System.out.println("  ├── Cold run:  " + coldTime + "ns");
        System.out.println("  ├── Hot run:   " + hotTime + "ns");
        System.out.println("  └── Speedup:   " + (coldTime / Math.max(1, hotTime)) + "x");
    }

    private static long sumArray(int[] arr) {
        long sum = 0;
        for (int v : arr) sum += v;
        return sum;
    }

    // ========================================================================
    // 5. JAVA MEMORY MODEL (JMM) & HAPPENS-BEFORE
    // ========================================================================
    static void javaMemoryModel() {
        System.out.println("\n=== 5. Java Memory Model (JMM) ===\n");

        System.out.println("""
              JAVA MEMORY MODEL:
              Thread'ler arasında memory visibility ve ordering garantileri.
              
              ┌──────────────────────────────────────────┐
              │              Main Memory                  │
              │  ┌───────────────────────────────────┐    │
              │  │    Shared Variables (heap)         │    │
              │  └───────────┬───────────┬───────────┘    │
              │              │           │                 │
              │  ┌───────────▼──┐  ┌─────▼───────────┐    │
              │  │ Thread 1     │  │ Thread 2         │    │
              │  │ ┌──────────┐ │  │ ┌──────────────┐ │    │
              │  │ │Local     │ │  │ │ Local        │ │    │
              │  │ │Cache/Reg │ │  │ │ Cache/Reg    │ │    │
              │  │ └──────────┘ │  │ └──────────────┘ │    │
              │  └──────────────┘  └──────────────────┘    │
              └──────────────────────────────────────────┘
              
              HAPPENS-BEFORE KURALLARI:
              1. Program Order   → Aynı thread'de önceki satır → sonraki satır
              2. Monitor Lock    → unlock() → aynı lock'ın lock()
              3. Volatile        → volatile write → volatile read
              4. Thread Start    → start() → thread'in run() başlangıcı
              5. Thread Join     → Thread'in sonu → join() dönüşü
              6. Final Fields    → Constructor'daki final init → referans kullanımı
              
              ⚠️  MEMORY VISIBILITY PROBLEMLERİ:
              
              // ❌ Thread 2 değişikliği görmeyebilir!
              boolean running = true;  
              
              // ✅ volatile ile visibility garanti
              volatile boolean running = true;
              
              VOLATILE vs SYNCHRONIZED vs ATOMIC:
              ┌────────────┬───────────┬────────────┬──────────────┐
              │            │ Visibility│ Atomicity  │ Ordering     │
              ├────────────┼───────────┼────────────┼──────────────┤
              │ volatile   │ ✅        │ ❌ (r/w ok)│ ✅           │
              │ synchronized│ ✅       │ ✅         │ ✅           │
              │ Atomic*    │ ✅        │ ✅ (CAS)   │ ✅           │
              └────────────┴───────────┴────────────┴──────────────┘
              """);
    }

    // ========================================================================
    // 6. REFERENCE TYPES
    // ========================================================================
    static void referenceTypes() {
        System.out.println("\n=== 6. Reference Types ===\n");

        System.out.println("""
              REFERENCE TÜRLERİ (GC ile etkileşim):
              ┌───────────────┬────────────┬────────────────────────────────────┐
              │ Type          │ GC'd when? │ Kullanım                          │
              ├───────────────┼────────────┼────────────────────────────────────┤
              │ Strong        │ Unreachable│ Normal referans (default)          │
              │ Soft          │ Low memory │ Cache (memory-sensitive)           │
              │ Weak          │ Next GC    │ WeakHashMap, listeners             │
              │ Phantom       │ Finalized  │ Resource cleanup, off-heap memory  │
              └───────────────┴────────────┴────────────────────────────────────┘
              """);

        // Strong reference
        Object strong = new Object(); // GC toplayamaz (reachable)
        System.out.println("  Strong ref: " + strong);

        // Soft reference - bellek azaldığında temizlenir (cache için ideal)
        SoftReference<byte[]> softRef = new SoftReference<>(new byte[1024 * 1024]);
        System.out.println("  Soft ref available: " + (softRef.get() != null));

        // Weak reference - bir sonraki GC'de temizlenir
        WeakReference<Object> weakRef = new WeakReference<>(new Object());
        System.out.println("  Weak ref before GC: " + (weakRef.get() != null));
        System.gc(); // GC önerisi
        // GC sonrası weak ref muhtemelen null olur
        System.out.println("  Weak ref after GC:  " + (weakRef.get() != null));

        // WeakHashMap - key GC'lenince entry de silinir
        Map<Object, String> weakMap = new WeakHashMap<>();
        Object key = new Object();
        weakMap.put(key, "value");
        System.out.println("  WeakHashMap size: " + weakMap.size());
        key = null; // Strong referansı kaldır
        System.gc();
        // Entry muhtemelen temizlenir
        System.out.println("  WeakHashMap after GC: " + weakMap.size());

        // Phantom reference - finalization sonrası cleanup
        ReferenceQueue<Object> queue = new ReferenceQueue<>();
        PhantomReference<Object> phantomRef = new PhantomReference<>(new Object(), queue);
        System.out.println("  Phantom ref get(): " + phantomRef.get() + " (her zaman null)");
        System.out.println("  → Phantom ref: off-heap memory cleanup için kullanılır");
    }

    // ========================================================================
    // 7. ESCAPE ANALYSIS & SCALAR REPLACEMENT
    // ========================================================================
    static void escapeAnalysis() {
        System.out.println("\n=== 7. Escape Analysis ===\n");

        System.out.println("""
              ESCAPE ANALYSIS: JIT'in nesnenin scope'unu analiz etmesi
              
              1. NoEscape     → Nesne metot dışına çıkmıyor
                 → Stack allocation (heap'e gitmiyor, GC yok!)
                 → Scalar replacement (nesne alanlarına ayrılır)
              
              2. ArgEscape    → Nesne sadece çağrılan metoda geçiyor
                 → Partial optimizations
              
              3. GlobalEscape → Nesne thread/metot dışına çıkıyor
                 → Normal heap allocation
              
              ÖRNEK:
              """);

        // ✅ NoEscape - JIT bunu stack'e koyar veya scalar replacement yapar
        long start = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < 1_000_000; i++) {
            // Point nesnesi escape etmiyor → heap allocation yok!
            int[] point = new int[]{i, i * 2};
            sum += point[0] + point[1];
        }
        long time = (System.nanoTime() - start) / 1_000_000;
        System.out.println("  NoEscape (1M iterations): " + time + "ms, sum=" + sum);
        System.out.println("  → JIT optimizer: scalar replacement ile nesne oluşturmadan hesaplar");

        System.out.println("""
              
              LOCK ELISION (Escape Analysis sonucu):
              // JIT şunu optimize eder:
              synchronized(new Object()) {  // Lock anlamsız, kaldırılır
                  doWork();
              }
              
              PARAMETRELER:
              -XX:+DoEscapeAnalysis          → Escape analysis (default: on)
              -XX:+EliminateAllocations      → Scalar replacement (default: on)
              -XX:+EliminateLocks            → Lock elision (default: on)
              """);
    }

    // ========================================================================
    // 8. VIRTUAL THREADS (Java 21+)
    // ========================================================================
    static void virtualThreads() {
        System.out.println("\n=== 8. Virtual Threads (Java 21+) ===\n");

        System.out.println("""
              PLATFORM vs VIRTUAL THREADS:
              ┌──────────────────────┬────────────────────┬────────────────────┐
              │                      │ Platform Thread    │ Virtual Thread     │
              ├──────────────────────┼────────────────────┼────────────────────┤
              │ OS thread mapping    │ 1:1                │ M:N (multiplexed)  │
              │ Stack size           │ ~1MB               │ ~few KB            │
              │ Creation cost        │ Yüksek             │ Çok düşük          │
              │ Max count            │ ~thousands         │ millions           │
              │ Blocking I/O impact  │ Thread blocked     │ Carrier freed      │
              │ Context switch       │ OS level (pahalı)  │ JVM level (ucuz)   │
              │ İdeal kullanım       │ CPU-bound          │ I/O-bound          │
              └──────────────────────┴────────────────────┴────────────────────┘
              
              ARCHİTEKTÜR:
              ┌──────────────────────────────────────────┐
              │ Virtual Threads (millions)               │
              │ ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐    │
              │ │VT1│ │VT2│ │VT3│ │VT4│ │VT5│ │VT6│... │
              │ └─┬─┘ └─┬─┘ └─┬─┘ └─┬─┘ └─┬─┘ └─┬─┘    │
              │   │     │     │     │     │     │        │
              │   ▼     ▼     ▼     ▼     ▼     ▼        │
              │ ┌─────────────────────────────────────┐  │
              │ │   Carrier Threads (ForkJoinPool)     │  │
              │ │   (Platform threads = CPU count)     │  │
              │ └─────────────────────────────────────┘  │
              └──────────────────────────────────────────┘
              """);

        // Virtual threads demo
        System.out.println("  Virtual Threads Demo:");

        // Platform threads
        long start = System.nanoTime();
        try (var executor = Executors.newFixedThreadPool(100)) {
            for (int i = 0; i < 1000; i++) {
                executor.submit(() -> {
                    try { Thread.sleep(10); }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                });
            }
        }
        long platformTime = (System.nanoTime() - start) / 1_000_000;

        // Virtual threads
        start = System.nanoTime();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 1000; i++) {
                executor.submit(() -> {
                    try { Thread.sleep(10); }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                });
            }
        }
        long virtualTime = (System.nanoTime() - start) / 1_000_000;

        System.out.println("  ├── Platform threads (100 pool, 1000 tasks): " + platformTime + "ms");
        System.out.println("  ├── Virtual threads (1000 tasks):            " + virtualTime + "ms");
        System.out.println("  └── Virtual thread: " + Thread.ofVirtual().unstarted(() -> {}).isVirtual());

        System.out.println("""
              
              ⚠️  VIRTUAL THREAD KURALLARI:
              • ThreadLocal kullanma → ScopedValue kullan
              • synchronized blok → ReentrantLock kullan (pinning sorunu)
              • CPU-bound iş için kullanma → Platform thread kullan
              • Pool'lama → Direkt oluştur (çok ucuz)
              """);
    }

    // ========================================================================
    // 9. JVM MONITORING & DIAGNOSTICS
    // ========================================================================
    static void monitoringDiagnostics() {
        System.out.println("\n=== 9. JVM Monitoring & Diagnostics ===\n");

        System.out.println("""
              DIAGNOSTIC ARAÇLARI:
              ┌──────────────────┬──────────────────────────────────────────┐
              │ Araç             │ Kullanım                                │
              ├──────────────────┼──────────────────────────────────────────┤
              │ jps              │ Java process listesi                    │
              │ jstack PID       │ Thread dump (deadlock tespiti)          │
              │ jmap -heap PID   │ Heap özeti                              │
              │ jmap -histo PID  │ Object histogram                       │
              │ jmap -dump PID   │ Heap dump (MAT ile analiz)             │
              │ jstat -gc PID    │ GC istatistikleri                       │
              │ jcmd PID         │ Diagnostic commands                    │
              │ jfr              │ Java Flight Recorder                    │
              │ jconsole         │ GUI monitoring                          │
              │ async-profiler   │ Low-overhead profiling                  │
              │ MAT (Eclipse)    │ Heap dump analizi                       │
              │ Arthas           │ Online diagnostics                      │
              └──────────────────┴──────────────────────────────────────────┘
              
              TROUBLE-SHOOTING PLAYBOOK:
              
              🔴 OutOfMemoryError: Java heap space
              → jmap -dump:live,format=b,file=heap.hprof PID
              → MAT ile dominant tree analizi
              → Leak suspect report
              
              🔴 High CPU
              → top -Hp PID (thread CPU kullanımı)
              → jstack PID (thread'in ne yaptığını bul)
              → printf '%x\\n' TID (thread ID → hex)
              
              🔴 Deadlock
              → jstack PID | grep -A5 "deadlock"
              → jcmd PID Thread.print
              
              🔴 GC Thrashing
              → jstat -gcutil PID 1000
              → GC log analizi (GCViewer, GCEasy)
              → Heap artır veya memory leak ara
              
              JFR KULLANIMI (Production-safe):
              jcmd PID JFR.start duration=60s filename=recording.jfr
              → JDK Mission Control ile analiz
              """);

        // Thread info
        ThreadMXBean threadMX = ManagementFactory.getThreadMXBean();
        System.out.println("  Thread Bilgileri:");
        System.out.println("  ├── Active threads:  " + threadMX.getThreadCount());
        System.out.println("  ├── Peak threads:    " + threadMX.getPeakThreadCount());
        System.out.println("  ├── Daemon threads:  " + threadMX.getDaemonThreadCount());
        System.out.println("  └── Deadlocked:      " +
                (threadMX.findDeadlockedThreads() != null ? "YES!" : "None"));

        // JVM info
        RuntimeMXBean runtimeMX = ManagementFactory.getRuntimeMXBean();
        System.out.println("\n  JVM Bilgileri:");
        System.out.println("  ├── JVM: " + runtimeMX.getVmName() + " " + runtimeMX.getVmVersion());
        System.out.println("  ├── Uptime: " + runtimeMX.getUptime() + "ms");
        System.out.println("  └── Input Args: " + runtimeMX.getInputArguments());
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   JVM INTERNALS & DEEP DIVE                         ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        memoryArchitecture();
        garbageCollectionDeepDive();
        classLoadingMechanism();
        jitCompilation();
        javaMemoryModel();
        referenceTypes();
        escapeAnalysis();
        virtualThreads();
        monitoringDiagnostics();
    }
}

