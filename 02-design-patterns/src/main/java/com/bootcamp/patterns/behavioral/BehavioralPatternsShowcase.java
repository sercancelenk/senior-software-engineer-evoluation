package com.bootcamp.patterns.behavioral;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * ============================================================================
 * BEHAVIORAL DESIGN PATTERNS - Senior Developer Bootcamp
 * ============================================================================
 *
 * Nesneler arasındaki iletişim ve sorumluluk dağılımını organize eden pattern'lar:
 *
 * 1. STRATEGY      - Algoritma ailesini kapsüller, değiştirilebilir yapar
 * 2. OBSERVER      - Bir nesnedeki değişikliği dinleyicilere bildirir
 * 3. CHAIN OF RESPONSIBILITY - İsteği zincir boyunca işler
 * 4. TEMPLATE METHOD - Algoritmanın iskeletini tanımlar
 * 5. STATE         - Nesnenin davranışını durumuna göre değiştirir
 * 6. COMMAND       - İstekleri nesne olarak kapsüller (undo/redo)
 * ============================================================================
 */
public class BehavioralPatternsShowcase {

    // ========================================================================
    // 1. STRATEGY PATTERN
    // ========================================================================
    // Algoritmaları kapsüller ve birbirinin yerine kullanılabilir yapar.
    // Sorting, filtering, pricing, discount hesaplama gibi senaryolarda kullanılır.

    // Functional interface ile modern Strategy
    @FunctionalInterface
    interface DiscountStrategy {
        double applyDiscount(double price);
    }

    static class PricingEngine {
        // Built-in strategies
        public static final DiscountStrategy NO_DISCOUNT = price -> price;
        public static final DiscountStrategy PERCENT_10 = price -> price * 0.90;
        public static final DiscountStrategy PERCENT_20 = price -> price * 0.80;
        public static final DiscountStrategy BLACK_FRIDAY = price -> price * 0.50;

        // Conditional strategy
        public static DiscountStrategy conditionalDiscount(Predicate<Double> condition,
                                                           DiscountStrategy strategy) {
            return price -> condition.test(price) ? strategy.applyDiscount(price) : price;
        }

        // Composite strategy (birden fazla indirim)
        public static DiscountStrategy combine(DiscountStrategy... strategies) {
            return price -> {
                double result = price;
                for (DiscountStrategy s : strategies) {
                    result = s.applyDiscount(result);
                }
                return result;
            };
        }

        private DiscountStrategy strategy;

        public PricingEngine(DiscountStrategy strategy) {
            this.strategy = strategy;
        }

        public void setStrategy(DiscountStrategy strategy) {
            this.strategy = strategy;
        }

        public double calculatePrice(double originalPrice) {
            return strategy.applyDiscount(originalPrice);
        }
    }

    // ========================================================================
    // 2. OBSERVER PATTERN
    // ========================================================================
    // Pub-Sub mekanizması. Event-driven mimari temelini oluşturur.
    // Spring ApplicationEvent, Kafka consumers, UI event listeners hep Observer'dır.

    // Modern generic Observer
    static class EventBus<T> {
        private final Map<String, List<Consumer<T>>> subscribers = new HashMap<>();

        public void subscribe(String eventType, Consumer<T> handler) {
            subscribers.computeIfAbsent(eventType, k -> new ArrayList<>()).add(handler);
        }

        public void unsubscribe(String eventType, Consumer<T> handler) {
            subscribers.getOrDefault(eventType, Collections.emptyList()).remove(handler);
        }

        public void publish(String eventType, T event) {
            System.out.println("  [EventBus] Publishing event: " + eventType);
            subscribers.getOrDefault(eventType, Collections.emptyList())
                       .forEach(handler -> handler.accept(event));
        }
    }

    // Domain events
    record OrderCreatedEvent(String orderId, String userId, double amount) {}

    // ========================================================================
    // 3. CHAIN OF RESPONSIBILITY PATTERN
    // ========================================================================
    // İsteği bir zincir boyunca işler.
    // Servlet Filters, Spring Interceptors, Validation pipelines bu pattern'ı kullanır.

    static abstract class ValidationHandler<T> {
        private ValidationHandler<T> next;

        public ValidationHandler<T> setNext(ValidationHandler<T> next) {
            this.next = next;
            return next; // Fluent chaining
        }

        public final ValidationResult handle(T request) {
            ValidationResult result = validate(request);
            if (!result.isValid()) {
                return result;
            }
            if (next != null) {
                return next.handle(request);
            }
            return ValidationResult.success();
        }

        protected abstract ValidationResult validate(T request);
    }

    record ValidationResult(boolean isValid, String message) {
        static ValidationResult success() { return new ValidationResult(true, "OK"); }
        static ValidationResult failure(String message) { return new ValidationResult(false, message); }
    }

    record RegistrationRequest(String username, String email, String password, int age) {}

    static class UsernameValidator extends ValidationHandler<RegistrationRequest> {
        @Override
        protected ValidationResult validate(RegistrationRequest request) {
            if (request.username() == null || request.username().length() < 3) {
                return ValidationResult.failure("Username must be at least 3 characters");
            }
            System.out.println("  ✅ Username validation passed");
            return ValidationResult.success();
        }
    }

    static class EmailValidator extends ValidationHandler<RegistrationRequest> {
        @Override
        protected ValidationResult validate(RegistrationRequest request) {
            if (request.email() == null || !request.email().contains("@")) {
                return ValidationResult.failure("Invalid email format");
            }
            System.out.println("  ✅ Email validation passed");
            return ValidationResult.success();
        }
    }

    static class PasswordValidator extends ValidationHandler<RegistrationRequest> {
        @Override
        protected ValidationResult validate(RegistrationRequest request) {
            if (request.password() == null || request.password().length() < 8) {
                return ValidationResult.failure("Password must be at least 8 characters");
            }
            System.out.println("  ✅ Password validation passed");
            return ValidationResult.success();
        }
    }

    static class AgeValidator extends ValidationHandler<RegistrationRequest> {
        @Override
        protected ValidationResult validate(RegistrationRequest request) {
            if (request.age() < 18) {
                return ValidationResult.failure("Must be at least 18 years old");
            }
            System.out.println("  ✅ Age validation passed");
            return ValidationResult.success();
        }
    }

    // ========================================================================
    // 4. STATE PATTERN
    // ========================================================================
    // Nesnenin davranışını iç durumuna göre değiştirir.
    // Finite State Machine (FSM) implementasyonu.

    interface OrderState {
        void next(OrderContext context);
        void previous(OrderContext context);
        String getStatus();
    }

    static class OrderContext {
        private OrderState state;

        OrderContext() {
            this.state = new NewOrderState();
        }

        public void setState(OrderState state) {
            System.out.println("  State transition: " + this.state.getStatus() + " → " + state.getStatus());
            this.state = state;
        }

        public void next() { state.next(this); }
        public void previous() { state.previous(this); }
        public String getStatus() { return state.getStatus(); }
    }

    static class NewOrderState implements OrderState {
        @Override public void next(OrderContext ctx) { ctx.setState(new PaidOrderState()); }
        @Override public void previous(OrderContext ctx) { System.out.println("  ⚠️ Already at initial state"); }
        @Override public String getStatus() { return "NEW"; }
    }

    static class PaidOrderState implements OrderState {
        @Override public void next(OrderContext ctx) { ctx.setState(new ShippedOrderState()); }
        @Override public void previous(OrderContext ctx) { ctx.setState(new NewOrderState()); }
        @Override public String getStatus() { return "PAID"; }
    }

    static class ShippedOrderState implements OrderState {
        @Override public void next(OrderContext ctx) { ctx.setState(new DeliveredOrderState()); }
        @Override public void previous(OrderContext ctx) { ctx.setState(new PaidOrderState()); }
        @Override public String getStatus() { return "SHIPPED"; }
    }

    static class DeliveredOrderState implements OrderState {
        @Override public void next(OrderContext ctx) { System.out.println("  ⚠️ Already at final state"); }
        @Override public void previous(OrderContext ctx) { ctx.setState(new ShippedOrderState()); }
        @Override public String getStatus() { return "DELIVERED"; }
    }

    // ========================================================================
    // 5. COMMAND PATTERN
    // ========================================================================
    // İstekleri nesne olarak kapsüller. Undo/Redo, transaction, queue destekler.

    interface Command {
        void execute();
        void undo();
        String getDescription();
    }

    static class TextEditor {
        private StringBuilder content = new StringBuilder();

        public void insert(int position, String text) {
            content.insert(position, text);
        }

        public void delete(int position, int length) {
            content.delete(position, position + length);
        }

        public String getContent() { return content.toString(); }
    }

    static class InsertCommand implements Command {
        private final TextEditor editor;
        private final int position;
        private final String text;

        InsertCommand(TextEditor editor, int position, String text) {
            this.editor = editor;
            this.position = position;
            this.text = text;
        }

        @Override
        public void execute() {
            editor.insert(position, text);
        }

        @Override
        public void undo() {
            editor.delete(position, text.length());
        }

        @Override
        public String getDescription() {
            return "Insert '" + text + "' at position " + position;
        }
    }

    static class CommandHistory {
        private final Deque<Command> undoStack = new ArrayDeque<>();
        private final Deque<Command> redoStack = new ArrayDeque<>();

        public void execute(Command command) {
            command.execute();
            undoStack.push(command);
            redoStack.clear(); // Yeni komut sonrası redo temizlenir
            System.out.println("  Executed: " + command.getDescription());
        }

        public void undo() {
            if (undoStack.isEmpty()) {
                System.out.println("  Nothing to undo");
                return;
            }
            Command command = undoStack.pop();
            command.undo();
            redoStack.push(command);
            System.out.println("  Undone: " + command.getDescription());
        }

        public void redo() {
            if (redoStack.isEmpty()) {
                System.out.println("  Nothing to redo");
                return;
            }
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
            System.out.println("  Redone: " + command.getDescription());
        }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Behavioral Patterns Demo ===\n");

        // Strategy
        System.out.println("--- 1. Strategy ---");
        PricingEngine engine = new PricingEngine(PricingEngine.NO_DISCOUNT);
        System.out.println("  No discount: $" + engine.calculatePrice(100));

        engine.setStrategy(PricingEngine.PERCENT_20);
        System.out.println("  20% off: $" + engine.calculatePrice(100));

        engine.setStrategy(PricingEngine.combine(PricingEngine.PERCENT_10, PricingEngine.PERCENT_20));
        System.out.println("  10% + 20% off: $" + engine.calculatePrice(100));

        // Conditional: $50 üstü siparişlere %10 indirim
        engine.setStrategy(PricingEngine.conditionalDiscount(
                price -> price > 50, PricingEngine.PERCENT_10));
        System.out.println("  Conditional (>$50): $30 → $" + engine.calculatePrice(30));
        System.out.println("  Conditional (>$50): $80 → $" + engine.calculatePrice(80));

        // Observer
        System.out.println("\n--- 2. Observer ---");
        EventBus<OrderCreatedEvent> eventBus = new EventBus<>();
        eventBus.subscribe("order.created", event ->
                System.out.println("  📧 Email handler: Sending confirmation for " + event.orderId()));
        eventBus.subscribe("order.created", event ->
                System.out.println("  📊 Analytics handler: Tracking order $" + event.amount()));
        eventBus.subscribe("order.created", event ->
                System.out.println("  📦 Inventory handler: Reserving stock for " + event.orderId()));

        eventBus.publish("order.created", new OrderCreatedEvent("ORD-001", "user-1", 99.99));

        // Chain of Responsibility
        System.out.println("\n--- 3. Chain of Responsibility ---");
        var usernameValidator = new UsernameValidator();
        usernameValidator
                .setNext(new EmailValidator())
                .setNext(new PasswordValidator())
                .setNext(new AgeValidator());

        var validRequest = new RegistrationRequest("john", "john@email.com", "password123", 25);
        System.out.println("  Valid request result: " + usernameValidator.handle(validRequest));

        var invalidRequest = new RegistrationRequest("john", "invalid-email", "password123", 25);
        System.out.println("  Invalid request result: " + usernameValidator.handle(invalidRequest));

        // State
        System.out.println("\n--- 4. State ---");
        OrderContext order = new OrderContext();
        System.out.println("  Current: " + order.getStatus());
        order.next(); // NEW → PAID
        order.next(); // PAID → SHIPPED
        order.next(); // SHIPPED → DELIVERED
        order.next(); // Already final

        // Command (Undo/Redo)
        System.out.println("\n--- 5. Command (Undo/Redo) ---");
        TextEditor editor = new TextEditor();
        CommandHistory history = new CommandHistory();

        history.execute(new InsertCommand(editor, 0, "Hello"));
        history.execute(new InsertCommand(editor, 5, " World"));
        history.execute(new InsertCommand(editor, 11, "!"));
        System.out.println("  Content: '" + editor.getContent() + "'");

        history.undo();
        System.out.println("  After undo: '" + editor.getContent() + "'");

        history.undo();
        System.out.println("  After undo: '" + editor.getContent() + "'");

        history.redo();
        System.out.println("  After redo: '" + editor.getContent() + "'");
    }
}

