package com.bootcamp.eventdriven;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.stream.*;

/**
 * ============================================================================
 * EVENT-DRIVEN ARCHITECTURE - Senior Developer Bootcamp
 * ============================================================================
 *
 * İÇİNDEKİLER:
 * 1. Event-Driven Architecture Temelleri
 * 2. Event Sourcing
 * 3. CQRS (Command Query Responsibility Segregation)
 * 4. Saga Pattern (Orchestration & Choreography)
 * 5. Outbox Pattern (Transactional Outbox)
 * 6. Idempotency
 * 7. Event Store Implementation
 * ============================================================================
 */
public class EventDrivenShowcase {

    // ========================================================================
    // 1. EVENT-DRIVEN ARCHITECTURE FUNDAMENTALS
    // ========================================================================
    static void fundamentals() {
        System.out.println("=== 1. Event-Driven Architecture ===\n");

        System.out.println("""
              EVENT-DRIVEN PATTERNS:
              
              1. EVENT NOTIFICATION:
              ┌──────────┐  event  ┌──────────┐
              │ Service A │ ──────→ │ Service B │
              └──────────┘         └──────────┘
              → "Bir şey oldu" bildirimi, minimal veri
              
              2. EVENT-CARRIED STATE TRANSFER:
              ┌──────────┐  event+data  ┌──────────┐
              │ Service A │ ──────────→  │ Service B │
              └──────────┘              └──────────┘
              → Event içinde tüm veri var, query'ye gerek yok
              
              3. EVENT SOURCING:
              ┌───────────────────────────────────┐
              │ Event Store                        │
              │ ┌─────┬─────┬─────┬─────┬─────┐   │
              │ │ E1  │ E2  │ E3  │ E4  │ E5  │   │
              │ └─────┴─────┴─────┴─────┴─────┘   │
              │         ↓ replay                    │
              │ Current State = f(E1, E2, ..., En) │
              └───────────────────────────────────┘
              → State'i event'lerden türet (append-only log)
              
              4. CQRS:
              ┌─────────┐              ┌──────────────┐
              │ Command  │ ──────────→ │ Write Model   │
              └─────────┘              └──────┬───────┘
                                              │ events
              ┌─────────┐              ┌──────▼───────┐
              │ Query    │ ←────────── │ Read Model    │
              └─────────┘              └──────────────┘
              → Yazma ve okuma modellerini ayır
              """);
    }

    // ========================================================================
    // 2. EVENT SOURCING IMPLEMENTATION
    // ========================================================================

    // Domain Events
    sealed interface BankEvent {
        String accountId();
        Instant timestamp();
    }
    record AccountCreated(String accountId, String owner, Instant timestamp) implements BankEvent {}
    record MoneyDeposited(String accountId, double amount, Instant timestamp) implements BankEvent {}
    record MoneyWithdrawn(String accountId, double amount, Instant timestamp) implements BankEvent {}
    record AccountClosed(String accountId, String reason, Instant timestamp) implements BankEvent {}

    // Aggregate - Event'lerden state oluştur
    static class BankAccount {
        private String id;
        private String owner;
        private double balance;
        private boolean active;
        private int version;

        // Event'lerden aggregate rebuild
        static BankAccount fromEvents(List<BankEvent> events) {
            BankAccount account = new BankAccount();
            events.forEach(account::apply);
            return account;
        }

        void apply(BankEvent event) {
            switch (event) {
                case AccountCreated e -> {
                    this.id = e.accountId();
                    this.owner = e.owner();
                    this.balance = 0;
                    this.active = true;
                }
                case MoneyDeposited e -> this.balance += e.amount();
                case MoneyWithdrawn e -> this.balance -= e.amount();
                case AccountClosed e -> this.active = false;
            }
            this.version++;
        }

        @Override
        public String toString() {
            return String.format("Account{id=%s, owner=%s, balance=%.2f, active=%s, version=%d}",
                    id, owner, balance, active, version);
        }
    }

    // Event Store
    static class EventStore {
        private final Map<String, List<BankEvent>> store = new ConcurrentHashMap<>();

        void append(String streamId, BankEvent event) {
            store.computeIfAbsent(streamId, k -> new CopyOnWriteArrayList<>()).add(event);
        }

        List<BankEvent> getEvents(String streamId) {
            return store.getOrDefault(streamId, List.of());
        }

        List<BankEvent> getEventsAfterVersion(String streamId, int version) {
            List<BankEvent> events = store.getOrDefault(streamId, List.of());
            return events.subList(Math.min(version, events.size()), events.size());
        }

        List<BankEvent> getAllEvents() {
            return store.values().stream().flatMap(List::stream).toList();
        }
    }

    static void eventSourcingDemo() {
        System.out.println("\n=== 2. Event Sourcing Demo ===\n");

        EventStore eventStore = new EventStore();
        String accountId = "ACC-001";
        Instant now = Instant.now();

        // Command'ler → Event'ler üret
        eventStore.append(accountId, new AccountCreated(accountId, "Ali Veli", now));
        eventStore.append(accountId, new MoneyDeposited(accountId, 1000, now.plusSeconds(1)));
        eventStore.append(accountId, new MoneyDeposited(accountId, 500, now.plusSeconds(2)));
        eventStore.append(accountId, new MoneyWithdrawn(accountId, 200, now.plusSeconds(3)));

        // Event'lerden state rebuild
        List<BankEvent> events = eventStore.getEvents(accountId);
        BankAccount account = BankAccount.fromEvents(events);

        System.out.println("  Events:");
        events.forEach(e -> System.out.println("    " + e));
        System.out.println("\n  Rebuilt State: " + account);

        // Time travel: İlk 2 event'ten state
        BankAccount pastState = BankAccount.fromEvents(events.subList(0, 2));
        System.out.println("  Past State (v2): " + pastState);

        System.out.println("""
              
              EVENT SOURCING AVANTAJLARI:
              ✅ Complete audit trail (tam iz)
              ✅ Time travel (geçmişe dönüş)
              ✅ Replay & rebuild (yeniden oluşturma)
              ✅ Debug kolaylığı
              ✅ CQRS ile birlikte güçlü
              
              DEZAVANTAJLARI:
              ❌ Complexity artışı
              ❌ Event schema evolution (versioning)
              ❌ Eventual consistency (not immediate)
              ❌ Snapshot gereksinimi (uzun event stream'ler)
              """);
    }

    // ========================================================================
    // 3. CQRS IMPLEMENTATION
    // ========================================================================

    // Command side
    interface Command {}
    record CreateAccountCommand(String accountId, String owner) implements Command {}
    record DepositCommand(String accountId, double amount) implements Command {}
    record WithdrawCommand(String accountId, double amount) implements Command {}

    // Command Handler
    static class AccountCommandHandler {
        private final EventStore eventStore;

        AccountCommandHandler(EventStore eventStore) {
            this.eventStore = eventStore;
        }

        List<BankEvent> handle(Command command) {
            Instant now = Instant.now();
            List<BankEvent> events = switch (command) {
                case CreateAccountCommand c -> List.of(new AccountCreated(c.accountId(), c.owner(), now));
                case DepositCommand c -> {
                    // Business rule validation
                    if (c.amount() <= 0) throw new IllegalArgumentException("Amount must be positive");
                    yield List.of(new MoneyDeposited(c.accountId(), c.amount(), now));
                }
                case WithdrawCommand c -> {
                    BankAccount account = BankAccount.fromEvents(eventStore.getEvents(c.accountId()));
                    if (account.balance < c.amount()) throw new IllegalArgumentException("Insufficient funds");
                    yield List.of(new MoneyWithdrawn(c.accountId(), c.amount(), now));
                }
                default -> throw new UnsupportedOperationException("Unknown command: " + command);
            };
            events.forEach(e -> eventStore.append(((BankEvent) e).accountId(), (BankEvent) e));
            return events;
        }
    }

    // Read model (Query side)
    static class AccountReadModel {
        private final Map<String, AccountView> views = new ConcurrentHashMap<>();

        record AccountView(String id, String owner, double balance, int transactionCount) {}

        void project(BankEvent event) {
            switch (event) {
                case AccountCreated e ->
                        views.put(e.accountId(), new AccountView(e.accountId(), e.owner(), 0, 0));
                case MoneyDeposited e ->
                        views.computeIfPresent(e.accountId(), (id, v) ->
                                new AccountView(id, v.owner(), v.balance() + e.amount(), v.transactionCount() + 1));
                case MoneyWithdrawn e ->
                        views.computeIfPresent(e.accountId(), (id, v) ->
                                new AccountView(id, v.owner(), v.balance() - e.amount(), v.transactionCount() + 1));
                case AccountClosed e -> {}
            }
        }

        Optional<AccountView> getAccount(String id) {
            return Optional.ofNullable(views.get(id));
        }
    }

    static void cqrsDemo() {
        System.out.println("=== 3. CQRS Demo ===\n");

        EventStore store = new EventStore();
        AccountCommandHandler commandHandler = new AccountCommandHandler(store);
        AccountReadModel readModel = new AccountReadModel();

        // Commands (Write)
        commandHandler.handle(new CreateAccountCommand("ACC-100", "Ayse"));
        commandHandler.handle(new DepositCommand("ACC-100", 5000));
        commandHandler.handle(new WithdrawCommand("ACC-100", 1500));

        // Project events to read model
        store.getEvents("ACC-100").forEach(readModel::project);

        // Query (Read)
        readModel.getAccount("ACC-100").ifPresent(view ->
                System.out.println("  Read Model: " + view));

        System.out.println("""
              
              CQRS NE ZAMAN KULLANILIR:
              ✅ Read/Write oranı çok farklıysa (read-heavy)
              ✅ Farklı read model'ler gerekiyorsa (list, search, report)
              ✅ Scaling gereksinimleri farklıysa
              ✅ Event sourcing ile birlikte
              ❌ Basit CRUD uygulamalarda gereksiz karmaşıklık
              """);
    }

    // ========================================================================
    // 4. SAGA PATTERN
    // ========================================================================
    static void sagaPattern() {
        System.out.println("=== 4. Saga Pattern ===\n");

        System.out.println("""
              SAGA: Distributed transaction yerine, her servisin kendi
              transaction'ını yapıp, hata durumunda compensating action çalıştırması.
              
              ORCHESTRATION SAGA:
              ┌────────────────────────────────────────────────┐
              │                 Saga Orchestrator               │
              │                                                │
              │  Step 1          Step 2          Step 3         │
              │  ┌─────────┐    ┌─────────┐    ┌─────────┐    │
              │  │ Order   │ →  │ Payment │ →  │ Ship    │    │
              │  │ Service │    │ Service │    │ Service │    │
              │  └─────────┘    └─────────┘    └─────────┘    │
              │                                                │
              │  Compensate:    Compensate:    Compensate:      │
              │  Cancel Order   Refund         Cancel Shipment  │
              └────────────────────────────────────────────────┘
              
              CHOREOGRAPHY SAGA:
              ┌──────────┐  event  ┌──────────┐  event  ┌──────────┐
              │  Order   │ ──────→ │ Payment  │ ──────→ │ Shipping │
              │  Service │ ←────── │ Service  │ ←────── │ Service  │
              └──────────┘  comp   └──────────┘  comp   └──────────┘
              
              Her servis bir sonraki adımı tetikler veya compensate eder.
              """);

        // Orchestration Saga demo
        System.out.println("  Saga Execution Demo:");

        record SagaStep(String name, Runnable execute, Runnable compensate) {}

        List<SagaStep> steps = List.of(
                new SagaStep("Create Order",
                        () -> System.out.println("    ✅ Order created"),
                        () -> System.out.println("    ↩️  Order cancelled")),
                new SagaStep("Reserve Inventory",
                        () -> System.out.println("    ✅ Inventory reserved"),
                        () -> System.out.println("    ↩️  Inventory released")),
                new SagaStep("Process Payment",
                        () -> { throw new RuntimeException("Payment failed!"); },
                        () -> System.out.println("    ↩️  Payment refunded"))
        );

        // Execute saga with compensation
        List<SagaStep> completed = new ArrayList<>();
        try {
            for (SagaStep step : steps) {
                System.out.println("  → Executing: " + step.name());
                step.execute().run();
                completed.add(step);
            }
            System.out.println("  Saga completed successfully!");
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
            System.out.println("  → Compensating...");
            // Reverse order compensation
            for (int i = completed.size() - 1; i >= 0; i--) {
                completed.get(i).compensate().run();
            }
        }
    }

    // ========================================================================
    // 5. OUTBOX PATTERN & IDEMPOTENCY
    // ========================================================================
    static void outboxAndIdempotency() {
        System.out.println("\n=== 5. Outbox Pattern & Idempotency ===\n");

        System.out.println("""
              OUTBOX PATTERN:
              DB write ve event publish'i atomik yapmak için:
              
              ┌────────────────────────────────────────────────┐
              │  Service                                        │
              │  ┌──────────────────────────────────────────┐   │
              │  │  DB Transaction                          │   │
              │  │  1. UPDATE orders SET status='PAID'      │   │
              │  │  2. INSERT INTO outbox (event_data)      │   │
              │  └──────────────────────────────────────────┘   │
              │                                                 │
              │  ┌──────────────────────────────────────────┐   │
              │  │  Outbox Poller (CDC / Polling)           │   │
              │  │  → SELECT FROM outbox WHERE published=0  │   │
              │  │  → Publish to Kafka/RabbitMQ             │   │
              │  │  → UPDATE outbox SET published=1         │   │
              │  └──────────────────────────────────────────┘   │
              └────────────────────────────────────────────────┘
              
              CDC ALTERNATIVE: Debezium ile outbox table'ı dinle
              → Polling'den daha verimli, real-time
              
              ─────────────────────────────────────────────────
              
              IDEMPOTENCY:
              Aynı işlemi birden fazla kez çalıştırmak, tek kez çalıştırmakla
              aynı sonucu üretmelidir.
              
              ┌─────────────────────────────────────────────────────┐
              │  Client                                             │
              │  POST /payments  {idempotency_key: "abc-123"}      │
              │                                                     │
              │  Server:                                            │
              │  1. idempotency_key DB'de var mı?                  │
              │     → Varsa: cached response döndür                │
              │     → Yoksa: işlemi yap, sonucu kaydet             │
              └─────────────────────────────────────────────────────┘
              
              IDEMPOTENT HTTP METHODS:
              ┌────────┬────────────┐
              │ GET    │ ✅ Idempotent│
              │ PUT    │ ✅ Idempotent│
              │ DELETE │ ✅ Idempotent│
              │ POST   │ ❌ NOT       │ → Idempotency key ile yapılabilir
              │ PATCH  │ ❌ NOT       │ → Depends on implementation
              └────────┴────────────┘
              """);

        // Idempotency key demo
        Map<String, String> processedRequests = new ConcurrentHashMap<>();

        Function<String, String> processPayment = (idempotencyKey) -> {
            return processedRequests.computeIfAbsent(idempotencyKey, key -> {
                System.out.println("  → Processing payment: " + key);
                return "Payment processed: " + key;
            });
        };

        // İlk çağrı - işlenir
        System.out.println("  " + processPayment.apply("PAY-001"));
        // İkinci çağrı - aynı sonuç, tekrar işlenmez
        System.out.println("  " + processPayment.apply("PAY-001") + " (cached)");
        // Farklı key - yeni işlem
        System.out.println("  " + processPayment.apply("PAY-002"));
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   EVENT-DRIVEN ARCHITECTURE                         ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        fundamentals();
        eventSourcingDemo();
        cqrsDemo();
        sagaPattern();
        outboxAndIdempotency();
    }
}

