package com.bootcamp.architecture;

import java.time.*;
import java.util.*;
import java.util.function.*;

/**
 * ============================================================================
 * SOFTWARE ARCHITECTURE PATTERNS - Senior Developer Bootcamp
 * ============================================================================
 *
 * İÇİNDEKİLER:
 * 1. Layered Architecture (N-Tier)
 * 2. Hexagonal Architecture (Ports & Adapters)
 * 3. Clean Architecture
 * 4. Onion Architecture
 * 5. Modular Monolith
 * 6. Strangler Fig Pattern
 * 7. Anti-Corruption Layer
 * 8. Architecture Decision Records (ADR)
 * 9. Architecture Trade-offs
 * ============================================================================
 */
public class SoftwareArchitectureShowcase {

    // ========================================================================
    // 1. LAYERED vs HEXAGONAL vs CLEAN ARCHITECTURE
    // ========================================================================
    static void architectureComparison() {
        System.out.println("=== 1. Architecture Patterns Comparison ===\n");

        System.out.println("""
              1. LAYERED (N-TIER) ARCHITECTURE:
              ┌─────────────────────────────┐
              │    Presentation Layer        │  → Controller, View
              ├─────────────────────────────┤
              │    Business Logic Layer      │  → Service, UseCase
              ├─────────────────────────────┤
              │    Data Access Layer         │  → Repository, DAO
              ├─────────────────────────────┤
              │    Database                  │  → PostgreSQL, MongoDB
              └─────────────────────────────┘
              ✅ Basit, anlaşılır
              ❌ Dependency yukarıdan aşağı → DB değişince tüm katmanlar etkilenir
              
              ─────────────────────────────────────────────────
              
              2. HEXAGONAL ARCHITECTURE (Ports & Adapters):
              
                        ┌─── REST API (Driving Adapter)
                        │
              ┌─────────▼──────────────────────────────────┐
              │         ╔══════════════════════╗            │
              │  Port → ║   Application Core   ║ ← Port    │
              │ (Input) ║   (Business Logic)   ║ (Output)  │
              │         ╚══════════════════════╝            │
              └──────────────────────┬─────────────────────┘
                                     │
                        ┌────────────┴────────────┐
                        │                         │
                   PostgreSQL              Kafka
                   (Driven Adapter)        (Driven Adapter)
              
              → Dependency: Dış → İç (Core hiçbir dış katmana bağımlı değil)
              → Port: Interface (ne yapılacak)
              → Adapter: Implementation (nasıl yapılacak)
              
              ─────────────────────────────────────────────────
              
              3. CLEAN ARCHITECTURE (Uncle Bob):
              
              ┌─────────────────────────────────────────┐
              │  Frameworks & Drivers (outermost)       │
              │  ┌──────────────────────────────────┐   │
              │  │  Interface Adapters               │   │
              │  │  ┌───────────────────────────┐    │   │
              │  │  │  Application Business     │    │   │
              │  │  │  ┌────────────────────┐   │    │   │
              │  │  │  │  Enterprise        │   │    │   │
              │  │  │  │  Business Rules    │   │    │   │
              │  │  │  │  (Entities)        │   │    │   │
              │  │  │  └────────────────────┘   │    │   │
              │  │  └───────────────────────────┘    │   │
              │  └──────────────────────────────────┘   │
              └─────────────────────────────────────────┘
              
              DEPENDENCY RULE: İç katman dış katmanı ASLA bilmez!
              Entities → Use Cases → Controllers → Frameworks
              """);
    }

    // ========================================================================
    // 2. HEXAGONAL ARCHITECTURE - PRACTICAL EXAMPLE
    // ========================================================================

    // === DOMAIN (innermost - no dependencies) ===
    record OrderId(String value) {}
    record Money(double amount, String currency) {
        Money add(Money other) {
            if (!currency.equals(other.currency)) throw new IllegalArgumentException("Currency mismatch");
            return new Money(amount + other.amount, currency);
        }
    }

    static class Order {
        private final OrderId id;
        private final List<OrderItem> items = new ArrayList<>();
        private OrderStatus status;
        private final Instant createdAt;

        Order(OrderId id) {
            this.id = id;
            this.status = OrderStatus.CREATED;
            this.createdAt = Instant.now();
        }

        void addItem(String product, int quantity, Money price) {
            if (status != OrderStatus.CREATED) throw new IllegalStateException("Cannot modify " + status + " order");
            items.add(new OrderItem(product, quantity, price));
        }

        Money totalAmount() {
            return items.stream()
                    .map(item -> new Money(item.price().amount() * item.quantity(), item.price().currency()))
                    .reduce(new Money(0, "TRY"), Money::add);
        }

        void confirm() {
            if (items.isEmpty()) throw new IllegalStateException("Cannot confirm empty order");
            this.status = OrderStatus.CONFIRMED;
        }

        OrderId id() { return id; }
        OrderStatus status() { return status; }
        List<OrderItem> items() { return Collections.unmodifiableList(items); }

        @Override
        public String toString() {
            return String.format("Order{%s, status=%s, items=%d, total=%s}",
                    id.value(), status, items.size(), totalAmount());
        }
    }

    record OrderItem(String product, int quantity, Money price) {}
    enum OrderStatus { CREATED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

    // === PORTS (interfaces at domain boundary) ===

    // Input Port (Driving) - Use Case
    interface CreateOrderUseCase {
        Order execute(CreateOrderCommand command);
    }
    record CreateOrderCommand(String orderId, List<OrderItemCommand> items) {}
    record OrderItemCommand(String product, int quantity, double price) {}

    // Output Port (Driven) - Domain needs from outside
    interface OrderRepository {
        void save(Order order);
        Optional<Order> findById(OrderId id);
    }

    interface OrderEventPublisher {
        void publish(OrderEvent event);
    }

    record OrderEvent(String type, OrderId orderId, Instant timestamp) {}

    // === APPLICATION SERVICE (Use Case implementation) ===
    static class CreateOrderService implements CreateOrderUseCase {
        private final OrderRepository repository;
        private final OrderEventPublisher eventPublisher;

        CreateOrderService(OrderRepository repository, OrderEventPublisher eventPublisher) {
            this.repository = repository;
            this.eventPublisher = eventPublisher;
        }

        @Override
        public Order execute(CreateOrderCommand command) {
            Order order = new Order(new OrderId(command.orderId()));
            command.items().forEach(item ->
                    order.addItem(item.product(), item.quantity(), new Money(item.price(), "TRY")));
            order.confirm();
            repository.save(order);
            eventPublisher.publish(new OrderEvent("ORDER_CREATED", order.id(), Instant.now()));
            return order;
        }
    }

    // === ADAPTERS (outermost - infrastructure) ===

    // Driven Adapter: In-Memory Repository
    static class InMemoryOrderRepository implements OrderRepository {
        private final Map<OrderId, Order> store = new HashMap<>();
        @Override
        public void save(Order order) {
            store.put(order.id(), order);
            System.out.println("    [DB] Order saved: " + order.id().value());
        }
        @Override
        public Optional<Order> findById(OrderId id) { return Optional.ofNullable(store.get(id)); }
    }

    // Driven Adapter: Console Event Publisher
    static class ConsoleEventPublisher implements OrderEventPublisher {
        @Override
        public void publish(OrderEvent event) {
            System.out.println("    [EVENT] " + event.type() + ": " + event.orderId().value());
        }
    }

    static void hexagonalDemo() {
        System.out.println("\n=== 2. Hexagonal Architecture Demo ===\n");

        // Wire adapters (normally done by DI container)
        OrderRepository repo = new InMemoryOrderRepository();
        OrderEventPublisher publisher = new ConsoleEventPublisher();
        CreateOrderUseCase useCase = new CreateOrderService(repo, publisher);

        // Driving Adapter (simulated REST controller)
        CreateOrderCommand command = new CreateOrderCommand("ORD-001", List.of(
                new OrderItemCommand("Laptop", 1, 15000),
                new OrderItemCommand("Mouse", 2, 500)
        ));

        Order order = useCase.execute(command);
        System.out.println("  Result: " + order);
        System.out.println("\n  → Domain logic framework'ten bağımsız!");
        System.out.println("  → Repository'yi PostgreSQL, MongoDB ile değiştirebilirsin");
        System.out.println("  → Event publisher'ı Kafka, RabbitMQ ile değiştirebilirsin");
    }

    // ========================================================================
    // 3. MODULAR MONOLITH
    // ========================================================================
    static void modularMonolith() {
        System.out.println("\n=== 3. Modular Monolith ===\n");

        System.out.println("""
              MODULAR MONOLITH: Monolith + iyi modül sınırları
              
              ┌───────────────────────────────────────────────────┐
              │                 Single Deployment                  │
              │  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
              │  │   Order     │ │   Payment   │ │  Inventory  │ │
              │  │   Module    │ │   Module    │ │   Module    │ │
              │  │             │ │             │ │             │ │
              │  │ ┌─────────┐ │ │ ┌─────────┐ │ │ ┌─────────┐ │ │
              │  │ │ Domain  │ │ │ │ Domain  │ │ │ │ Domain  │ │ │
              │  │ │ Service │ │ │ │ Service │ │ │ │ Service │ │ │
              │  │ │ Repo    │ │ │ │ Repo    │ │ │ │ Repo    │ │ │
              │  │ └─────────┘ │ │ └─────────┘ │ │ └─────────┘ │ │
              │  └──────┬──────┘ └──────┬──────┘ └──────┬──────┘ │
              │         │ Public API    │ Public API    │         │
              │         └───────────────┴───────────────┘         │
              │                  Internal Event Bus               │
              └───────────────────────────────────────────────────┘
              
              KURALLAR:
              1. Modüller arası iletişim sadece PUBLIC API ile
              2. Başka modülün DB'sine doğrudan erişim YOK
              3. Her modülün kendi schema'sı var
              4. Modüller arası event-driven communication
              5. İleride microservice'e geçiş kolay olmalı
              
              MONOLITH → MICROSERVICE YOLCULUĞU:
              1. Big Ball of Mud
              2. Modular Monolith ← En doğru başlangıç noktası!
              3. Microservices (gerektiğinde)
              
              "Don't start with microservices. Start with a modular monolith
               and extract services when you have a good reason." - Sam Newman
              """);
    }

    // ========================================================================
    // 4. STRANGLER FIG PATTERN
    // ========================================================================
    static void stranglerFig() {
        System.out.println("=== 4. Strangler Fig Pattern ===\n");

        System.out.println("""
              Legacy sistemi kademeli olarak yeni sistemle değiştirme.
              
              PHASE 1: Proxy/Facade ekle
              ┌──────────┐     ┌──────────┐     ┌──────────────┐
              │ Client   │ ──→ │  Proxy   │ ──→ │ Legacy       │
              └──────────┘     └──────────┘     │ System       │
                                                └──────────────┘
              
              PHASE 2: Yeni servis ekle, trafiği yönlendir
              ┌──────────┐     ┌──────────┐ ──→ ┌──────────────┐
              │ Client   │ ──→ │  Proxy   │     │ Legacy (old) │
              └──────────┘     └────┬─────┘     └──────────────┘
                                    │
                                    └─────────→ ┌──────────────┐
                                                │ New Service  │
                                                └──────────────┘
              
              PHASE 3: Legacy kaldır
              ┌──────────┐     ┌──────────┐     ┌──────────────┐
              │ Client   │ ──→ │  Proxy   │ ──→ │ New System   │
              └──────────┘     └──────────┘     └──────────────┘
              
              UYGULAMA:
              • Feature flag ile trafik yönlendirme
              • Canary deployment ile kademeli geçiş
              • A/B testing ile doğrulama
              • Rollback planı her zaman hazır
              """);

        // Strangler Fig demo
        interface LegacyService { String process(String input); }
        interface NewService { String process(String input); }

        LegacyService legacy = input -> "Legacy processed: " + input;
        NewService modern = input -> "Modern processed: " + input.toUpperCase();

        // Feature flag based routing
        boolean useNewService = true;
        Function<String, String> proxy = input -> {
            if (useNewService) {
                System.out.println("  → Routing to NEW service");
                return modern.process(input);
            } else {
                System.out.println("  → Routing to LEGACY service");
                return legacy.process(input);
            }
        };

        System.out.println("  " + proxy.apply("hello world"));
    }

    // ========================================================================
    // 5. ANTI-CORRUPTION LAYER (ACL)
    // ========================================================================
    static void antiCorruptionLayer() {
        System.out.println("\n=== 5. Anti-Corruption Layer ===\n");

        System.out.println("""
              Dış/legacy sistemi kendi domain modelinizi kirletmeden entegre edin.
              
              ┌──────────────┐     ┌─────────────────┐     ┌──────────────┐
              │ Your Domain  │ ──→ │ Anti-Corruption  │ ──→ │ External     │
              │ Model        │     │ Layer (ACL)       │     │ System       │
              │              │ ←── │ - Translator      │ ←── │ (Legacy/3rd │
              │ Order        │     │ - Facade          │     │  party)      │
              │ Customer     │     │ - Adapter         │     │ ORDR, CSTMR  │
              └──────────────┘     └─────────────────┘     └──────────────┘
              
              ACL SORUMLULUKLARI:
              1. Model Translation: Dış model → İç model dönüşümü
              2. Protocol Translation: SOAP → REST, XML → JSON
              3. Data Mapping: Legacy field isimleri → Domain field isimleri
              4. Validation: Dış verinin iç kurallara uygunluğu
              """);

        // ACL Demo
        // Legacy system returns ugly data
        record LegacyCustomerDTO(String CSTMR_ID, String CSTMR_NM, String CSTMR_EMAIL, int CSTMR_TYP) {}

        // Our clean domain model (simplified - no enum in local context)
        record Customer(String id, String name, String email, String type) {}

        // Anti-Corruption Layer
        Function<LegacyCustomerDTO, Customer> translator = legacy -> new Customer(
                legacy.CSTMR_ID(),
                legacy.CSTMR_NM(),
                legacy.CSTMR_EMAIL(),
                legacy.CSTMR_TYP() == 1 ? "INDIVIDUAL" : "CORPORATE"
        );

        var legacyData = new LegacyCustomerDTO("C001", "Ali Veli", "ali@mail.com", 1);
        var customer = translator.apply(legacyData);
        System.out.println("  Legacy: " + legacyData);
        System.out.println("  Clean:  " + customer);
    }

    // ========================================================================
    // 6. ARCHITECTURE TRADE-OFFS
    // ========================================================================
    static void architectureTradeoffs() {
        System.out.println("\n=== 6. Architecture Trade-offs ===\n");

        System.out.println("""
              ┌────────────────────┬──────────────────────────────────────────┐
              │ Pattern            │ Ne zaman kullan?                         │
              ├────────────────────┼──────────────────────────────────────────┤
              │ Layered            │ Basit CRUD, küçük ekip, POC             │
              │ Hexagonal          │ Testability önemli, dış bağımlılıklar   │
              │ Clean Architecture │ Complex domain, uzun ömürlü proje       │
              │ Modular Monolith   │ Başlangıç, belirsiz sınırlar            │
              │ Microservices      │ Büyük ekip, bağımsız deploy gereksinimi │
              │ Event-Driven       │ Loosely coupled, async processing       │
              │ CQRS + ES          │ Complex domain, audit, high read/write  │
              └────────────────────┴──────────────────────────────────────────┘
              
              MİMARİ KARAR KRİTERLERİ:
              1. Ekip büyüklüğü ve yetkinliği
              2. Değişim hızı ve domain karmaşıklığı
              3. Ölçeklendirme gereksinimleri
              4. Deployment bağımsızlığı
              5. Organizasyonel yapı (Conway's Law)
              
              CONWAY'S LAW:
              "Organizasyonlar, kendi iletişim yapılarının kopyası olan
               sistemler tasarlar."
              
              → 3 ekip = 3 mikroservis eğilimi
              → Mimariyi organizasyonla uyumlu yap
              
              ARCHITECTURE DECISION RECORD (ADR):
              ┌─────────────────────────────────────────┐
              │ # ADR-001: Hexagonal Architecture       │
              │                                         │
              │ Status: Accepted                        │
              │ Date: 2024-01-15                        │
              │                                         │
              │ Context: DB ve messaging altyapısı      │
              │ değişebilir, testability kritik.         │
              │                                         │
              │ Decision: Hexagonal Architecture        │
              │ kullanacağız.                            │
              │                                         │
              │ Consequences:                           │
              │ + Framework bağımsız domain             │
              │ + Kolay test edilebilir                 │
              │ - Daha fazla boilerplate                │
              │ - Ekip öğrenme eğrisi                  │
              └─────────────────────────────────────────┘
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   SOFTWARE ARCHITECTURE PATTERNS                    ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        architectureComparison();
        hexagonalDemo();
        modularMonolith();
        stranglerFig();
        antiCorruptionLayer();
        architectureTradeoffs();
    }
}

