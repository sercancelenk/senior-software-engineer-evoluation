package com.bootcamp.reactive;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;

/**
 * ============================================================================
 * REACTIVE PROGRAMMING & REACTIVE MANIFESTO - Senior Developer Bootcamp
 * ============================================================================
 *
 * REACTIVE MANIFESTO (4 temel prensip):
 * ┌─────────────────────────────────────────────────────────────────┐
 * │ 1. RESPONSIVE  : Sistem zamanında cevap verir                  │
 * │ 2. RESILIENT   : Hata durumunda bile çalışmaya devam eder     │
 * │ 3. ELASTIC     : Yük altında ölçeklenir                       │
 * │ 4. MESSAGE-DRIVEN: Asenkron mesajlaşma ile haberleşir         │
 * └─────────────────────────────────────────────────────────────────┘
 *
 * REACTIVE STREAMS (java.util.concurrent.Flow - Java 9+):
 * - Publisher   : Veri yayınlar
 * - Subscriber  : Veri tüketir
 * - Subscription: Backpressure kontrolü
 * - Processor   : Publisher + Subscriber
 *
 * PROJECT REACTOR (Spring WebFlux):
 * - Mono<T>     : 0 veya 1 eleman (Optional benzeri ama async)
 * - Flux<T>     : 0..N eleman (Stream benzeri ama async)
 *
 * KEY OPERATORS:
 * - map()           : Dönüştürme
 * - flatMap()       : Async dönüştürme
 * - filter()        : Filtreleme
 * - zip()           : Birleştirme
 * - retry()         : Tekrar deneme
 * - onErrorResume() : Hata recovery
 * - timeout()       : Zaman aşımı
 * - buffer()        : Gruplama
 * - switchIfEmpty()  : Boş durumda alternatif
 *
 * BACKPRESSURE STRATEJİLERİ:
 * - BUFFER  : Tamponla (bellek riski)
 * - DROP    : Yeni gelen veriyi at
 * - LATEST  : Sadece en sonuncuyu tut
 * - ERROR   : Hata fırlat
 * ============================================================================
 */
public class ReactiveShowcase {

    // ========================================================================
    // SIMPLE REACTIVE STREAM (Pure Java - No external libs)
    // ========================================================================

    // Publisher benzeri: Veri akışı oluşturur
    @FunctionalInterface
    interface SimplePublisher<T> {
        void subscribe(SimpleSubscriber<T> subscriber);
    }

    interface SimpleSubscriber<T> {
        void onNext(T item);
        void onError(Throwable error);
        void onComplete();
    }

    // Mono benzeri: 0 veya 1 değer
    static class SimpleMono<T> {
        private final Supplier<T> supplier;
        private Throwable error;

        private SimpleMono(Supplier<T> supplier) {
            this.supplier = supplier;
        }

        static <T> SimpleMono<T> just(T value) {
            return new SimpleMono<>(() -> value);
        }

        static <T> SimpleMono<T> empty() {
            return new SimpleMono<>(() -> null);
        }

        static <T> SimpleMono<T> error(Throwable error) {
            SimpleMono<T> mono = new SimpleMono<>(() -> null);
            mono.error = error;
            return mono;
        }

        static <T> SimpleMono<T> fromCallable(Callable<T> callable) {
            return new SimpleMono<>(() -> {
                try { return callable.call(); }
                catch (Exception e) { throw new RuntimeException(e); }
            });
        }

        <R> SimpleMono<R> map(Function<T, R> mapper) {
            return new SimpleMono<>(() -> {
                T value = supplier.get();
                return value != null ? mapper.apply(value) : null;
            });
        }

        <R> SimpleMono<R> flatMap(Function<T, SimpleMono<R>> mapper) {
            return new SimpleMono<>(() -> {
                T value = supplier.get();
                if (value == null) return null;
                return mapper.apply(value).block();
            });
        }

        SimpleMono<T> filter(Predicate<T> predicate) {
            return new SimpleMono<>(() -> {
                T value = supplier.get();
                return value != null && predicate.test(value) ? value : null;
            });
        }

        SimpleMono<T> onErrorReturn(T fallback) {
            return new SimpleMono<>(() -> {
                try { return supplier.get(); }
                catch (Exception e) { return fallback; }
            });
        }

        SimpleMono<T> defaultIfEmpty(T defaultValue) {
            return new SimpleMono<>(() -> {
                T value = supplier.get();
                return value != null ? value : defaultValue;
            });
        }

        T block() {
            if (error != null) throw new RuntimeException(error);
            return supplier.get();
        }

        void subscribe(Consumer<T> onNext, Consumer<Throwable> onError) {
            try {
                T value = block();
                if (value != null) onNext.accept(value);
            } catch (Exception e) {
                onError.accept(e);
            }
        }
    }

    // Flux benzeri: 0..N değer akışı
    static class SimpleFlux<T> {
        private final List<T> items;

        private SimpleFlux(List<T> items) {
            this.items = new ArrayList<>(items);
        }

        @SafeVarargs
        static <T> SimpleFlux<T> just(T... values) {
            return new SimpleFlux<>(Arrays.asList(values));
        }

        static <T> SimpleFlux<T> fromIterable(Iterable<T> iterable) {
            List<T> list = new ArrayList<>();
            iterable.forEach(list::add);
            return new SimpleFlux<>(list);
        }

        <R> SimpleFlux<R> map(Function<T, R> mapper) {
            List<R> mapped = new ArrayList<>();
            for (T item : items) {
                mapped.add(mapper.apply(item));
            }
            return new SimpleFlux<>(mapped);
        }

        SimpleFlux<T> filter(Predicate<T> predicate) {
            List<T> filtered = new ArrayList<>();
            for (T item : items) {
                if (predicate.test(item)) filtered.add(item);
            }
            return new SimpleFlux<>(filtered);
        }

        <R> SimpleFlux<R> flatMap(Function<T, SimpleFlux<R>> mapper) {
            List<R> result = new ArrayList<>();
            for (T item : items) {
                result.addAll(mapper.apply(item).collectList());
            }
            return new SimpleFlux<>(result);
        }

        SimpleFlux<T> take(int n) {
            return new SimpleFlux<>(items.subList(0, Math.min(n, items.size())));
        }

        SimpleFlux<T> skip(int n) {
            return new SimpleFlux<>(items.subList(Math.min(n, items.size()), items.size()));
        }

        <R> R reduce(R identity, BiFunction<R, T, R> accumulator) {
            R result = identity;
            for (T item : items) {
                result = accumulator.apply(result, item);
            }
            return result;
        }

        SimpleFlux<T> distinct() {
            return new SimpleFlux<>(new ArrayList<>(new LinkedHashSet<>(items)));
        }

        List<T> collectList() {
            return Collections.unmodifiableList(items);
        }

        void subscribe(Consumer<T> onNext) {
            items.forEach(onNext);
        }

        long count() {
            return items.size();
        }
    }

    // ========================================================================
    // REACTIVE PATTERNS IN PRACTICE
    // ========================================================================

    // Event-Driven Architecture ile Reactive
    static class ReactiveEventProcessor {
        private final Map<String, List<Consumer<Object>>> handlers = new HashMap<>();

        <T> void on(String eventType, Consumer<T> handler) {
            handlers.computeIfAbsent(eventType, k -> new ArrayList<>())
                    .add(event -> handler.accept((T) event));
        }

        void emit(String eventType, Object event) {
            handlers.getOrDefault(eventType, Collections.emptyList())
                    .forEach(handler -> {
                        CompletableFuture.runAsync(() -> handler.accept(event))
                                .exceptionally(ex -> {
                                    System.out.println("  [Error] " + ex.getMessage());
                                    return null;
                                });
                    });
        }
    }

    // ========================================================================
    // BACKPRESSURE SIMULATION
    // ========================================================================
    static class BackpressureDemo {
        // Buffer strategy
        static <T> List<T> bufferStrategy(List<T> incoming, int bufferSize) {
            if (incoming.size() <= bufferSize) return incoming;
            System.out.println("  [Backpressure] Buffering " + incoming.size() + " items (max: " + bufferSize + ")");
            return incoming.subList(0, bufferSize);
        }

        // Drop strategy
        static <T> List<T> dropStrategy(List<T> incoming, int capacity) {
            if (incoming.size() <= capacity) return incoming;
            int dropped = incoming.size() - capacity;
            System.out.println("  [Backpressure] Dropped " + dropped + " items");
            return incoming.subList(0, capacity);
        }

        // Latest strategy
        static <T> T latestStrategy(List<T> incoming) {
            System.out.println("  [Backpressure] Taking latest only from " + incoming.size() + " items");
            return incoming.get(incoming.size() - 1);
        }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) throws Exception {
        System.out.println("=== Reactive Programming Demo ===\n");

        // Mono operations
        System.out.println("--- 1. Mono (0..1 value) ---");
        String result = SimpleMono.just("Hello")
                .map(s -> s + " World")
                .map(String::toUpperCase)
                .filter(s -> s.length() > 5)
                .defaultIfEmpty("fallback")
                .block();
        System.out.println("  Mono result: " + result);

        // Error handling
        String errorResult = SimpleMono.<String>fromCallable(() -> {
                    throw new RuntimeException("Service unavailable");
                })
                .onErrorReturn("Default value")
                .block();
        System.out.println("  Error recovery: " + errorResult);

        // Flux operations
        System.out.println("\n--- 2. Flux (0..N values) ---");
        SimpleFlux.just(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
                .filter(n -> n % 2 == 0)
                .map(n -> n * n)
                .take(3)
                .subscribe(n -> System.out.println("  Even squared: " + n));

        // Flux chaining
        long count = SimpleFlux.just("Java", "Kotlin", "Scala", "Java", "Go", "Java")
                .filter(s -> s.equals("Java"))
                .count();
        System.out.println("  Java count: " + count);

        // FlatMap
        System.out.println("\n--- 3. FlatMap ---");
        SimpleFlux.just("Hello World", "Reactive Programming")
                .flatMap(s -> SimpleFlux.fromIterable(Arrays.asList(s.split(" "))))
                .map(String::toLowerCase)
                .distinct()
                .subscribe(word -> System.out.println("  Word: " + word));

        // Reduce
        int sum = SimpleFlux.just(1, 2, 3, 4, 5)
                .reduce(0, Integer::sum);
        System.out.println("  Sum: " + sum);

        // Backpressure
        System.out.println("\n--- 4. Backpressure ---");
        List<Integer> incoming = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> buffered = BackpressureDemo.bufferStrategy(incoming, 5);
        System.out.println("  Buffered: " + buffered);

        List<Integer> dropped = BackpressureDemo.dropStrategy(incoming, 3);
        System.out.println("  Dropped: " + dropped);

        int latest = BackpressureDemo.latestStrategy(incoming);
        System.out.println("  Latest: " + latest);

        // Reactive Event Processor
        System.out.println("\n--- 5. Reactive Event Processor ---");
        ReactiveEventProcessor processor = new ReactiveEventProcessor();
        processor.on("user.created", (String name) ->
                System.out.println("  [Email] Welcome email to: " + name));
        processor.on("user.created", (String name) ->
                System.out.println("  [Analytics] New user: " + name));
        processor.emit("user.created", "Alice");
        Thread.sleep(200); // Wait for async handlers

        // Reactive Manifesto summary
        System.out.println("\n--- Reactive Manifesto ---");
        System.out.println("""
              1. RESPONSIVE  → Timeout, Circuit Breaker, Fallback
              2. RESILIENT   → Retry, Bulkhead, Replication
              3. ELASTIC     → Auto-scaling, Load Balancing
              4. MESSAGE-DRIVEN → Async, Non-blocking, Backpressure
              
              Spring WebFlux vs Spring MVC:
              ┌──────────────┬──────────────────┬──────────────────────┐
              │              │ Spring MVC       │ Spring WebFlux       │
              ├──────────────┼──────────────────┼──────────────────────┤
              │ Model        │ Thread-per-req   │ Event Loop           │
              │ Blocking     │ Yes              │ No                   │
              │ Concurrency  │ Thread pool      │ Few threads, many req│
              │ I/O          │ Blocking I/O     │ Non-blocking I/O     │
              │ Return Types │ Object, List     │ Mono<T>, Flux<T>     │
              │ Best for     │ CRUD, traditional│ Streaming, high-conc │
              │ Server       │ Tomcat           │ Netty                │
              └──────────────┴──────────────────┴──────────────────────┘
              """);
    }
}

