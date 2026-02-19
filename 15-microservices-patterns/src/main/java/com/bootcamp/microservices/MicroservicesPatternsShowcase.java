package com.bootcamp.microservices;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;

/**
 * ============================================================================
 * MICROSERVICES & RESILIENCE PATTERNS - Senior Developer Bootcamp
 * ============================================================================
 *
 * MICROSERVICES PATTERNS:
 * 1. API Gateway         - Tek giriş noktası
 * 2. Service Discovery   - Servislerin birbirini bulması
 * 3. Circuit Breaker     - Hata yayılımını engelleme
 * 4. Retry               - Geçici hatalarda yeniden deneme
 * 5. Bulkhead            - Kaynak izolasyonu
 * 6. Timeout             - Zaman aşımı
 * 7. Saga Pattern        - Dağıtık transaction yönetimi
 * 8. CQRS                - Command Query Responsibility Segregation
 * 9. Event Sourcing      - Olaylarla durum yönetimi
 * 10. Sidecar/Ambassador - Cross-cutting concerns
 *
 * RESILIENCE PATTERNS (Resilience4j):
 * - CircuitBreaker, Retry, RateLimiter, Bulkhead, TimeLimiter
 * ============================================================================
 */
public class MicroservicesPatternsShowcase {

    // ========================================================================
    // 1. CIRCUIT BREAKER (Detailed Implementation)
    // ========================================================================
    static class CircuitBreaker {
        enum State { CLOSED, OPEN, HALF_OPEN }

        private State state = State.CLOSED;
        private int failureCount = 0;
        private int successCount = 0;
        private final int failureThreshold;
        private final int successThreshold;
        private final long openDurationMs;
        private long openedAt;

        CircuitBreaker(int failureThreshold, int successThreshold, long openDurationMs) {
            this.failureThreshold = failureThreshold;
            this.successThreshold = successThreshold;
            this.openDurationMs = openDurationMs;
        }

        <T> T execute(Supplier<T> action, Supplier<T> fallback) {
            if (state == State.OPEN) {
                if (System.currentTimeMillis() - openedAt >= openDurationMs) {
                    transitionTo(State.HALF_OPEN);
                } else {
                    System.out.println("    [CB] OPEN - using fallback");
                    return fallback.get();
                }
            }

            try {
                T result = action.get();
                onSuccess();
                return result;
            } catch (Exception e) {
                onFailure();
                return fallback.get();
            }
        }

        private void onSuccess() {
            if (state == State.HALF_OPEN) {
                successCount++;
                if (successCount >= successThreshold) {
                    transitionTo(State.CLOSED);
                }
            }
            failureCount = 0;
        }

        private void onFailure() {
            failureCount++;
            if (failureCount >= failureThreshold) {
                transitionTo(State.OPEN);
            }
        }

        private void transitionTo(State newState) {
            System.out.println("    [CB] " + state + " → " + newState);
            state = newState;
            if (newState == State.OPEN) openedAt = System.currentTimeMillis();
            if (newState == State.HALF_OPEN) { successCount = 0; }
            if (newState == State.CLOSED) { failureCount = 0; successCount = 0; }
        }
    }

    // ========================================================================
    // 2. RETRY PATTERN
    // ========================================================================
    static class RetryPolicy {
        private final int maxAttempts;
        private final long initialDelayMs;
        private final double backoffMultiplier;

        RetryPolicy(int maxAttempts, long initialDelayMs, double backoffMultiplier) {
            this.maxAttempts = maxAttempts;
            this.initialDelayMs = initialDelayMs;
            this.backoffMultiplier = backoffMultiplier;
        }

        <T> T execute(Supplier<T> action) {
            Exception lastException = null;
            long delay = initialDelayMs;

            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    T result = action.get();
                    if (attempt > 1) {
                        System.out.println("    [Retry] Succeeded on attempt " + attempt);
                    }
                    return result;
                } catch (Exception e) {
                    lastException = e;
                    System.out.println("    [Retry] Attempt " + attempt + "/" + maxAttempts +
                            " failed: " + e.getMessage());
                    if (attempt < maxAttempts) {
                        try { Thread.sleep(delay); } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                        }
                        delay = (long) (delay * backoffMultiplier);
                    }
                }
            }
            throw new RuntimeException("All " + maxAttempts + " attempts failed", lastException);
        }
    }

    // ========================================================================
    // 3. BULKHEAD PATTERN
    // ========================================================================
    // Kaynak izolasyonu - bir servis tüm kaynakları tüketmesin
    static class BulkheadSemaphore {
        private final Semaphore semaphore;
        private final String name;

        BulkheadSemaphore(String name, int maxConcurrent) {
            this.name = name;
            this.semaphore = new Semaphore(maxConcurrent);
        }

        <T> T execute(Supplier<T> action) {
            if (!semaphore.tryAcquire()) {
                System.out.println("    [Bulkhead:" + name + "] Rejected - max concurrency reached");
                throw new RuntimeException("Bulkhead full");
            }
            try {
                return action.get();
            } finally {
                semaphore.release();
            }
        }

        int availablePermits() { return semaphore.availablePermits(); }
    }

    // ========================================================================
    // 4. SAGA PATTERN (Orchestration-based)
    // ========================================================================
    static class SagaOrchestrator {
        private final List<SagaStep> steps = new ArrayList<>();

        record SagaStep(String name, Runnable action, Runnable compensation) {}

        SagaOrchestrator addStep(String name, Runnable action, Runnable compensation) {
            steps.add(new SagaStep(name, action, compensation));
            return this;
        }

        void execute() {
            List<SagaStep> completedSteps = new ArrayList<>();

            for (SagaStep step : steps) {
                try {
                    System.out.println("  [Saga] Executing: " + step.name());
                    step.action().run();
                    completedSteps.add(step);
                } catch (Exception e) {
                    System.out.println("  [Saga] ❌ Failed: " + step.name() + " - " + e.getMessage());
                    System.out.println("  [Saga] Starting compensation...");

                    // Reverse order compensation
                    Collections.reverse(completedSteps);
                    for (SagaStep completed : completedSteps) {
                        try {
                            System.out.println("  [Saga] Compensating: " + completed.name());
                            completed.compensation().run();
                        } catch (Exception ce) {
                            System.out.println("  [Saga] ⚠️ Compensation failed: " + completed.name());
                        }
                    }
                    throw new RuntimeException("Saga failed at step: " + step.name(), e);
                }
            }
            System.out.println("  [Saga] ✅ All steps completed successfully!");
        }
    }

    // ========================================================================
    // 5. CQRS (Command Query Responsibility Segregation)
    // ========================================================================
    // Yazma (Command) ve okuma (Query) modellerini ayır

    // Command side
    interface Command {}
    record CreateProductCommand(String name, double price) implements Command {}
    record UpdatePriceCommand(String productId, double newPrice) implements Command {}

    interface CommandHandler<T extends Command> {
        void handle(T command);
    }

    // Query side
    interface Query {}
    record GetProductQuery(String productId) implements Query {}
    record SearchProductsQuery(String keyword, int page) implements Query {}

    interface QueryHandler<Q extends Query, R> {
        R handle(Q query);
    }

    // Command Bus
    static class CommandBus {
        private final Map<Class<?>, CommandHandler<?>> handlers = new HashMap<>();

        <T extends Command> void register(Class<T> type, CommandHandler<T> handler) {
            handlers.put(type, handler);
        }

        @SuppressWarnings("unchecked")
        <T extends Command> void dispatch(T command) {
            CommandHandler<T> handler = (CommandHandler<T>) handlers.get(command.getClass());
            if (handler == null) throw new IllegalArgumentException("No handler for: " + command.getClass());
            System.out.println("  [CQRS] Dispatching command: " + command.getClass().getSimpleName());
            handler.handle(command);
        }
    }

    // ========================================================================
    // MICROSERVICES ARCHITECTURE OVERVIEW
    // ========================================================================
    static void architectureOverview() {
        System.out.println("""
              
              ┌─────────────────────────────────────────────────────────────────┐
              │                 MICROSERVICES ARCHITECTURE                       │
              ├─────────────────────────────────────────────────────────────────┤
              │                                                                 │
              │   Client → API Gateway → Service Discovery                     │
              │                ↓                                                │
              │   ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐         │
              │   │ User     │ │ Order    │ │ Payment  │ │ Notify   │         │
              │   │ Service  │ │ Service  │ │ Service  │ │ Service  │         │
              │   │          │ │          │ │          │ │          │         │
              │   │ UserDB   │ │ OrderDB  │ │ PayDB   │ │ -        │         │
              │   └──────────┘ └──────────┘ └──────────┘ └──────────┘         │
              │        ↕            ↕            ↕            ↕                │
              │   ┌──────────────────────────────────────────────┐              │
              │   │           Message Broker (Kafka)              │              │
              │   └──────────────────────────────────────────────┘              │
              │                                                                 │
              │   Cross-cutting: Config Server, Distributed Tracing,           │
              │                  Log Aggregation, Service Mesh                 │
              └─────────────────────────────────────────────────────────────────┘
              
              12 FACTOR APP:
              1. Codebase       - Tek codebase, çok deploy
              2. Dependencies   - Explicit dependency declaration
              3. Config         - Environment variables
              4. Backing services - URL ile bağlan
              5. Build/Release/Run - Strict separation
              6. Processes      - Stateless processes
              7. Port binding   - Self-contained
              8. Concurrency    - Process model ile scale
              9. Disposability  - Fast startup, graceful shutdown
              10. Dev/Prod parity - Ortamlar benzer olmalı
              11. Logs          - Stream olarak treat et
              12. Admin processes - One-off process olarak çalıştır
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Microservices Patterns Demo ===\n");

        // Circuit Breaker
        System.out.println("--- 1. Circuit Breaker ---");
        CircuitBreaker cb = new CircuitBreaker(3, 2, 1000);
        int[] callCount = {0};
        for (int i = 0; i < 7; i++) {
            String result = cb.execute(
                () -> {
                    callCount[0]++;
                    if (callCount[0] <= 3) throw new RuntimeException("Service down");
                    return "Success!";
                },
                () -> "Fallback response"
            );
            System.out.println("    Call " + (i + 1) + ": " + result);
        }

        // Retry
        System.out.println("\n--- 2. Retry with Exponential Backoff ---");
        RetryPolicy retry = new RetryPolicy(3, 100, 2.0);
        int[] retryCallCount = {0};
        try {
            String result = retry.execute(() -> {
                retryCallCount[0]++;
                if (retryCallCount[0] < 3) throw new RuntimeException("Temporary error");
                return "Success after retries!";
            });
            System.out.println("    Result: " + result);
        } catch (Exception e) {
            System.out.println("    Final failure: " + e.getMessage());
        }

        // Bulkhead
        System.out.println("\n--- 3. Bulkhead ---");
        BulkheadSemaphore bulkhead = new BulkheadSemaphore("payment-service", 3);
        System.out.println("    Available permits: " + bulkhead.availablePermits());
        bulkhead.execute(() -> { System.out.println("    Processing payment..."); return "OK"; });

        // Saga
        System.out.println("\n--- 4. Saga Pattern ---");
        SagaOrchestrator saga = new SagaOrchestrator()
            .addStep("Reserve Stock",
                () -> System.out.println("    Stock reserved"),
                () -> System.out.println("    Stock released"))
            .addStep("Process Payment",
                () -> System.out.println("    Payment processed"),
                () -> System.out.println("    Payment refunded"))
            .addStep("Create Shipment",
                () -> System.out.println("    Shipment created"),
                () -> System.out.println("    Shipment cancelled"));
        saga.execute();

        // Saga with failure
        System.out.println("\n--- Saga with Failure ---");
        try {
            new SagaOrchestrator()
                .addStep("Step 1", () -> System.out.println("    Step 1 done"), () -> System.out.println("    Step 1 undone"))
                .addStep("Step 2", () -> { throw new RuntimeException("Payment failed!"); }, () -> System.out.println("    Step 2 undone"))
                .addStep("Step 3", () -> System.out.println("    Step 3 done"), () -> System.out.println("    Step 3 undone"))
                .execute();
        } catch (Exception e) {
            System.out.println("    Saga result: " + e.getMessage());
        }

        // CQRS
        System.out.println("\n--- 5. CQRS ---");
        CommandBus commandBus = new CommandBus();
        commandBus.register(CreateProductCommand.class,
            cmd -> System.out.println("    Creating product: " + cmd.name() + " $" + cmd.price()));
        commandBus.register(UpdatePriceCommand.class,
            cmd -> System.out.println("    Updating price of " + cmd.productId() + " to $" + cmd.newPrice()));

        commandBus.dispatch(new CreateProductCommand("Laptop", 999.99));
        commandBus.dispatch(new UpdatePriceCommand("PROD-1", 899.99));

        architectureOverview();
    }
}

