package com.bootcamp.ddd;

import java.time.LocalDateTime;
import java.util.*;

/**
 * ============================================================================
 * DOMAIN-DRIVEN DESIGN (DDD) - Senior Developer Bootcamp
 * ============================================================================
 *
 * DDD'nin temel yapı taşları:
 *
 * STRATEGIC PATTERNS (Büyük resim):
 * 1. Bounded Context   - Her context kendi domain modeline sahip
 * 2. Ubiquitous Language - Domain uzmanları ile ortak dil
 * 3. Context Mapping   - Bounded Context'ler arası ilişki
 *
 * TACTICAL PATTERNS (Kod seviyesi):
 * 1. Entity            - Kimliği olan nesne
 * 2. Value Object      - Kimliksiz, değer bazlı nesne
 * 3. Aggregate         - Tutarlılık sınırı
 * 4. Aggregate Root    - Aggregate'e tek giriş noktası
 * 5. Domain Event      - Önemli iş olayları
 * 6. Repository        - Aggregate persistence
 * 7. Domain Service    - Entity'ye ait olmayan iş mantığı
 * 8. Application Service - Use case orchestration
 * 9. Factory           - Karmaşık nesne oluşturma
 * ============================================================================
 */
public class DDDShowcase {

    // ========================================================================
    // VALUE OBJECTS - Kimliksiz, eşitliği değerlerine göre belirlenir
    // ========================================================================

    // ✅ Value Object: Immutable, validation ile
    record Money(double amount, String currency) {
        Money {
            if (amount < 0) throw new IllegalArgumentException("Amount cannot be negative");
            if (currency == null || currency.length() != 3) throw new IllegalArgumentException("Invalid currency");
        }

        Money add(Money other) {
            assertSameCurrency(other);
            return new Money(amount + other.amount, currency);
        }

        Money subtract(Money other) {
            assertSameCurrency(other);
            if (amount < other.amount) throw new IllegalArgumentException("Insufficient amount");
            return new Money(amount - other.amount, currency);
        }

        Money multiply(int quantity) {
            return new Money(amount * quantity, currency);
        }

        private void assertSameCurrency(Money other) {
            if (!currency.equals(other.currency)) {
                throw new IllegalArgumentException("Currency mismatch: " + currency + " vs " + other.currency);
            }
        }
    }

    record Address(String street, String city, String zipCode, String country) {
        Address {
            Objects.requireNonNull(street, "Street required");
            Objects.requireNonNull(city, "City required");
            Objects.requireNonNull(country, "Country required");
        }
    }

    record EmailAddress(String value) {
        EmailAddress {
            if (value == null || !value.contains("@")) {
                throw new IllegalArgumentException("Invalid email: " + value);
            }
        }
    }

    // ========================================================================
    // DOMAIN EVENTS - İş alanında önemli olaylar
    // ========================================================================
    sealed interface DomainEvent permits OrderCreated, OrderItemAdded, OrderPlaced, OrderCancelled {
        String aggregateId();
        LocalDateTime occurredAt();
    }

    record OrderCreated(String aggregateId, String customerId, LocalDateTime occurredAt) implements DomainEvent {}
    record OrderItemAdded(String aggregateId, String productId, int quantity, LocalDateTime occurredAt) implements DomainEvent {}
    record OrderPlaced(String aggregateId, Money totalAmount, LocalDateTime occurredAt) implements DomainEvent {}
    record OrderCancelled(String aggregateId, String reason, LocalDateTime occurredAt) implements DomainEvent {}

    // ========================================================================
    // ENTITY - Kimliği olan nesne
    // ========================================================================
    static class OrderItem {
        private final String productId;
        private final String productName;
        private final Money unitPrice;
        private int quantity;

        OrderItem(String productId, String productName, Money unitPrice, int quantity) {
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
            this.productId = productId;
            this.productName = productName;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        Money calculateSubtotal() {
            return unitPrice.multiply(quantity);
        }

        void increaseQuantity(int amount) {
            if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
            this.quantity += amount;
        }

        String getProductId() { return productId; }
        int getQuantity() { return quantity; }

        @Override
        public String toString() {
            return productName + " x" + quantity + " @ " + unitPrice;
        }
    }

    // ========================================================================
    // AGGREGATE ROOT - Tutarlılık sınırı ve tek giriş noktası
    // ========================================================================
    static class Order {
        // Aggregate Root identity
        private final String orderId;
        private final String customerId;

        // Aggregate internal state
        private final List<OrderItem> items = new ArrayList<>();
        private OrderStatus status;
        private Money totalAmount;
        private final LocalDateTime createdAt;

        // Domain Events (event sourcing ready)
        private final List<DomainEvent> domainEvents = new ArrayList<>();

        enum OrderStatus { DRAFT, PLACED, PAID, SHIPPED, DELIVERED, CANCELLED }

        // ✅ Factory method - karmaşık oluşturma mantığını kapsüller
        static Order create(String customerId) {
            return new Order(customerId);
        }

        private Order(String customerId) {
            this.orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
            this.customerId = Objects.requireNonNull(customerId);
            this.status = OrderStatus.DRAFT;
            this.totalAmount = new Money(0, "TRY");
            this.createdAt = LocalDateTime.now();

            // Domain event
            registerEvent(new OrderCreated(orderId, customerId, LocalDateTime.now()));
        }

        // ✅ Rich domain model - iş mantığı entity içinde
        void addItem(String productId, String productName, Money unitPrice, int quantity) {
            assertDraftStatus();

            // Business rule: Aynı üründen varsa miktarını artır
            Optional<OrderItem> existing = items.stream()
                    .filter(i -> i.getProductId().equals(productId))
                    .findFirst();

            if (existing.isPresent()) {
                existing.get().increaseQuantity(quantity);
            } else {
                items.add(new OrderItem(productId, productName, unitPrice, quantity));
            }

            recalculateTotal();
            registerEvent(new OrderItemAdded(orderId, productId, quantity, LocalDateTime.now()));
        }

        void removeItem(String productId) {
            assertDraftStatus();
            items.removeIf(i -> i.getProductId().equals(productId));
            recalculateTotal();
        }

        // ✅ Business invariant koruması
        void place() {
            assertDraftStatus();
            if (items.isEmpty()) {
                throw new IllegalStateException("Cannot place empty order");
            }
            this.status = OrderStatus.PLACED;
            registerEvent(new OrderPlaced(orderId, totalAmount, LocalDateTime.now()));
        }

        void cancel(String reason) {
            if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
                throw new IllegalStateException("Cannot cancel shipped/delivered order");
            }
            this.status = OrderStatus.CANCELLED;
            registerEvent(new OrderCancelled(orderId, reason, LocalDateTime.now()));
        }

        // ✅ Invariant guard
        private void assertDraftStatus() {
            if (status != OrderStatus.DRAFT) {
                throw new IllegalStateException("Order can only be modified in DRAFT status. Current: " + status);
            }
        }

        private void recalculateTotal() {
            Money total = new Money(0, "TRY");
            for (OrderItem item : items) {
                total = total.add(item.calculateSubtotal());
            }
            this.totalAmount = total;
        }

        // Event handling
        private void registerEvent(DomainEvent event) {
            domainEvents.add(event);
        }

        List<DomainEvent> getDomainEvents() {
            return Collections.unmodifiableList(domainEvents);
        }

        void clearEvents() {
            domainEvents.clear();
        }

        // Getters (no setters - encapsulation!)
        String getOrderId() { return orderId; }
        OrderStatus getStatus() { return status; }
        Money getTotalAmount() { return totalAmount; }
        int getItemCount() { return items.size(); }

        @Override
        public String toString() {
            return "Order{id=" + orderId + ", status=" + status + ", total=" + totalAmount + ", items=" + items + "}";
        }
    }

    // ========================================================================
    // REPOSITORY - Aggregate Root'lar için persistence
    // ========================================================================
    interface OrderRepository {
        Order findById(String orderId);
        void save(Order order);
        List<Order> findByCustomerId(String customerId);
    }

    // ========================================================================
    // DOMAIN SERVICE - Entity'ye ait olmayan iş mantığı
    // ========================================================================
    static class PricingDomainService {
        // Fiyatlama kuralları birden fazla aggregate'e bağlı
        Money calculateDiscount(Order order, String customerTier) {
            Money total = order.getTotalAmount();
            double discountRate = switch (customerTier) {
                case "GOLD" -> 0.15;
                case "SILVER" -> 0.10;
                case "BRONZE" -> 0.05;
                default -> 0.0;
            };
            return new Money(total.amount() * discountRate, total.currency());
        }
    }

    // ========================================================================
    // APPLICATION SERVICE (Use Case)
    // ========================================================================
    static class PlaceOrderUseCase {
        // Dependencies (injected)
        // private final OrderRepository orderRepository;
        // private final EventPublisher eventPublisher;

        // Use case: Sipariş oluştur ve yerleştir
        Order execute(String customerId, List<ItemRequest> items) {
            // 1. Aggregate oluştur
            Order order = Order.create(customerId);

            // 2. İş mantığını çalıştır
            for (ItemRequest item : items) {
                order.addItem(item.productId, item.productName,
                        new Money(item.price, "TRY"), item.quantity);
            }

            // 3. Siparişi yerleştir
            order.place();

            // 4. Persist (orderRepository.save(order))
            // 5. Domain event'leri publish et
            // order.getDomainEvents().forEach(eventPublisher::publish);
            // order.clearEvents();

            return order;
        }

        record ItemRequest(String productId, String productName, double price, int quantity) {}
    }

    // ========================================================================
    // DDD ARCHITECTURAL LAYERS
    // ========================================================================
    static void architectureOverview() {
        System.out.println("""
              
              ┌─────────────────────────────────────────────────────────────┐
              │                    DDD LAYERED ARCHITECTURE                  │
              ├─────────────────────────────────────────────────────────────┤
              │  PRESENTATION (Controller/API)                              │
              │    - HTTP endpoints, GraphQL resolvers                      │
              │    - Request/Response mapping                               │
              │    - Input validation (format only)                         │
              ├─────────────────────────────────────────────────────────────┤
              │  APPLICATION (Use Cases / Services)                         │
              │    - Orchestration, transaction yönetimi                    │
              │    - Domain entity'leri koordine eder                       │
              │    - İş mantığı İÇERMEZ!                                   │
              ├─────────────────────────────────────────────────────────────┤
              │  DOMAIN (Core Business Logic) ← En önemli katman!          │
              │    - Entities, Value Objects, Aggregates                    │
              │    - Domain Services                                       │
              │    - Domain Events                                         │
              │    - Repository Interfaces                                 │
              │    - HİÇBİR framework bağımlılığı yok!                     │
              ├─────────────────────────────────────────────────────────────┤
              │  INFRASTRUCTURE                                             │
              │    - Repository implementations (JPA, Mongo)               │
              │    - External service adapters                             │
              │    - Messaging (Kafka, RabbitMQ)                           │
              │    - Configuration                                         │
              └─────────────────────────────────────────────────────────────┘
              
              BOUNDED CONTEXT Örnekleri (E-commerce):
              ┌─────────┐ ┌─────────┐ ┌──────────┐ ┌──────────┐
              │ Catalog  │ │ Orders  │ │ Payment  │ │ Shipping │
              │ Context  │ │ Context │ │ Context  │ │ Context  │
              │          │ │         │ │          │ │          │
              │ Product  │ │ Order   │ │ Payment  │ │ Shipment │
              │ Category │ │ OrderItem││ Invoice  │ │ Tracking │
              │ Price    │ │ Customer│ │ Refund   │ │ Address  │
              └─────────┘ └─────────┘ └──────────┘ └──────────┘
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Domain-Driven Design Demo ===\n");

        // Value Objects
        System.out.println("--- 1. Value Objects ---");
        Money price1 = new Money(100, "TRY");
        Money price2 = new Money(50, "TRY");
        System.out.println("  " + price1 + " + " + price2 + " = " + price1.add(price2));

        // Aggregate Root usage
        System.out.println("\n--- 2. Aggregate Root ---");
        Order order = Order.create("customer-1");
        order.addItem("PROD-1", "Laptop", new Money(15000, "TRY"), 1);
        order.addItem("PROD-2", "Mouse", new Money(500, "TRY"), 2);
        order.addItem("PROD-2", "Mouse", new Money(500, "TRY"), 1); // Quantity increase
        System.out.println("  " + order);

        // Place order
        order.place();
        System.out.println("  Status after place: " + order.getStatus());

        // Domain events
        System.out.println("\n--- 3. Domain Events ---");
        order.getDomainEvents().forEach(event -> System.out.println("  Event: " + event));

        // Try to modify placed order
        System.out.println("\n--- 4. Business Rule Enforcement ---");
        try {
            order.addItem("PROD-3", "Keyboard", new Money(300, "TRY"), 1);
        } catch (IllegalStateException e) {
            System.out.println("  ✅ Business rule enforced: " + e.getMessage());
        }

        // Cancel order
        order.cancel("Customer request");
        System.out.println("  Status after cancel: " + order.getStatus());

        // Use Case
        System.out.println("\n--- 5. Use Case (Application Service) ---");
        PlaceOrderUseCase useCase = new PlaceOrderUseCase();
        Order newOrder = useCase.execute("customer-2", List.of(
            new PlaceOrderUseCase.ItemRequest("PROD-1", "Tablet", 8000, 1),
            new PlaceOrderUseCase.ItemRequest("PROD-2", "Case", 200, 2)
        ));
        System.out.println("  " + newOrder);

        // Architecture overview
        architectureOverview();
    }
}

