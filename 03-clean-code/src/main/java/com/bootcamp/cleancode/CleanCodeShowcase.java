package com.bootcamp.cleancode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ============================================================================
 * CLEAN CODE PRATİKLERİ - Senior Developer Bootcamp
 * ============================================================================
 *
 * Robert C. Martin'in "Clean Code" kitabından temel prensipler:
 *
 * 1. MEANINGFUL NAMES     - Anlamlı isimlendirme
 * 2. FUNCTIONS            - Küçük, tek amaçlı fonksiyonlar
 * 3. ERROR HANDLING       - Hata yönetimi
 * 4. DRY / KISS / YAGNI   - Temel prensipler
 * 5. CODE SMELLS          - Kod kokuları ve çözümleri
 * 6. GUARD CLAUSES        - Erken dönüş
 * 7. IMMUTABILITY         - Değişmezlik
 * ============================================================================
 */
public class CleanCodeShowcase {

    // ========================================================================
    // 1. MEANINGFUL NAMES (Anlamlı İsimlendirme)
    // ========================================================================

    // ❌ KÖTÜ: Anlaşılmaz değişken ve metot isimleri
    static class BadNaming {
        int d; // elapsed time in days
        List<int[]> theList; // game board cells

        // Bu metot ne yapıyor? Hiçbir fikrimiz yok.
        List<int[]> getThem() {
            List<int[]> list1 = new ArrayList<>();
            for (int[] x : theList) {
                if (x[0] == 4) list1.add(x);
            }
            return list1;
        }
    }

    // ✅ İYİ: Kendini açıklayan isimler
    static class GameBoard {
        static final int STATUS_INDEX = 0;
        static final int FLAGGED = 4;

        private final List<int[]> cells;

        GameBoard(List<int[]> cells) {
            this.cells = cells;
        }

        /**
         * İsim kendini açıklıyor: Bayraklı hücreleri getir.
         * Artık int[] yerine domain nesnesi de kullanılabilir.
         */
        List<int[]> getFlaggedCells() {
            return cells.stream()
                    .filter(cell -> cell[STATUS_INDEX] == FLAGGED)
                    .collect(Collectors.toList());
        }
    }

    // İsimlendirme kuralları:
    // - Sınıflar: İsim veya isim tamlaması (UserAccount, OrderProcessor)
    // - Metotlar: Fiil veya fiil tamlaması (calculateTotal, sendEmail)
    // - Boolean: is/has/can prefix (isActive, hasPermission, canDelete)
    // - Sabitler: UPPER_SNAKE_CASE (MAX_RETRY_COUNT, DEFAULT_TIMEOUT)
    // - Kısaltmalardan kaçın: btn → button, msg → message, calc → calculate

    // ========================================================================
    // 2. FUNCTIONS (Küçük, Tek Amaçlı Fonksiyonlar)
    // ========================================================================

    // ❌ KÖTÜ: God method - Her şeyi yapan dev fonksiyon
    static class BadFunctions {
        void processOrder(Map<String, Object> orderData) {
            // Validate
            String email = (String) orderData.get("email");
            if (email == null || !email.contains("@")) throw new RuntimeException("Invalid email");
            // Calculate total
            double total = 0;
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) orderData.get("items");
            for (var item : items) {
                double price = (double) item.get("price");
                int qty = (int) item.get("quantity");
                total += price * qty;
            }
            // Apply discount
            if (total > 100) total *= 0.9;
            // Save to database, send email, update inventory...
            // 200 satır daha...
        }
    }

    // ✅ İYİ: Her fonksiyon tek bir iş yapar
    record OrderItem(String productId, String name, double price, int quantity) {
        double subtotal() { return price * quantity; }
    }

    record Order(String id, String customerEmail, List<OrderItem> items, double total) {}

    static class OrderProcessor {

        public Order processOrder(String email, List<OrderItem> items) {
            validateEmail(email);
            validateItems(items);

            double total = calculateTotal(items);
            double discountedTotal = applyDiscount(total);

            return new Order(generateOrderId(), email, items, discountedTotal);
        }

        // Her metot tek bir şey yapar ve ismi ne yaptığını açıklar
        private void validateEmail(String email) {
            if (email == null || !email.contains("@")) {
                throw new IllegalArgumentException("Invalid email: " + email);
            }
        }

        private void validateItems(List<OrderItem> items) {
            if (items == null || items.isEmpty()) {
                throw new IllegalArgumentException("Order must contain at least one item");
            }
        }

        private double calculateTotal(List<OrderItem> items) {
            return items.stream()
                    .mapToDouble(OrderItem::subtotal)
                    .sum();
        }

        private double applyDiscount(double total) {
            return total > 100 ? total * 0.9 : total;
        }

        private String generateOrderId() {
            return "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        }
    }

    // ========================================================================
    // 3. ERROR HANDLING (Hata Yönetimi)
    // ========================================================================

    // ❌ KÖTÜ: Generic exception, null döndürme
    static class BadErrorHandling {
        Object findUser(String id) {
            try {
                // database call
                return null; // Kullanıcı bulunamazsa null döner - NullPointerException riski!
            } catch (Exception e) { // Generic catch - hangi hata olduğunu bilemeyiz
                e.printStackTrace(); // Log yerine console'a yazma
                return null;
            }
        }
    }

    // ✅ İYİ: Custom exceptions, Optional, proper logging
    static class UserNotFoundException extends RuntimeException {
        private final String userId;

        UserNotFoundException(String userId) {
            super("User not found: " + userId);
            this.userId = userId;
        }

        public String getUserId() { return userId; }
    }

    static class InsufficientBalanceException extends RuntimeException {
        InsufficientBalanceException(double balance, double required) {
            super(String.format("Insufficient balance. Current: %.2f, Required: %.2f", balance, required));
        }
    }

    // Optional ile null safety
    static class UserRepository {
        private final Map<String, String> users = Map.of(
            "1", "Alice",
            "2", "Bob"
        );

        // ✅ null yerine Optional döner
        public Optional<String> findById(String id) {
            return Optional.ofNullable(users.get(id));
        }

        // ✅ Bulunamazsa anlamlı exception fırlatır
        public String findByIdOrThrow(String id) {
            return findById(id)
                    .orElseThrow(() -> new UserNotFoundException(id));
        }
    }

    // ========================================================================
    // 4. GUARD CLAUSES (Erken Dönüş)
    // ========================================================================

    // ❌ KÖTÜ: Derin iç içe if-else (Arrow Anti-pattern)
    static class BadGuardClauses {
        String processRequest(String request, boolean isAuthenticated, boolean hasPermission) {
            if (request != null) {
                if (isAuthenticated) {
                    if (hasPermission) {
                        if (request.length() > 0) {
                            return "Processed: " + request;
                        } else {
                            return "Empty request";
                        }
                    } else {
                        return "No permission";
                    }
                } else {
                    return "Not authenticated";
                }
            } else {
                return "Null request";
            }
        }
    }

    // ✅ İYİ: Guard clauses ile düz ve okunabilir kod
    static class GoodGuardClauses {
        String processRequest(String request, boolean isAuthenticated, boolean hasPermission) {
            if (request == null) return "Null request";
            if (!isAuthenticated) return "Not authenticated";
            if (!hasPermission) return "No permission";
            if (request.isEmpty()) return "Empty request";

            // Ana iş mantığı - happy path
            return "Processed: " + request;
        }
    }

    // ========================================================================
    // 5. DRY / KISS / YAGNI
    // ========================================================================

    /**
     * DRY (Don't Repeat Yourself):
     * - Aynı bilgi veya mantık birden fazla yerde olmamalı
     * - Extract method, extract class ile tekrarı ortadan kaldır
     *
     * KISS (Keep It Simple, Stupid):
     * - En basit çözüm genellikle en iyi çözümdür
     * - Over-engineering'den kaçın
     *
     * YAGNI (You Ain't Gonna Need It):
     * - İleride lazım olabilir diye kod yazma
     * - Sadece şu an gereken kodu yaz
     */

    // ✅ DRY: Tekrarlanan formatlama mantığını tek yere topla
    static class MoneyFormatter {
        private static final String DEFAULT_CURRENCY = "TRY";

        public static String format(double amount) {
            return format(amount, DEFAULT_CURRENCY);
        }

        public static String format(double amount, String currency) {
            return String.format("%s %.2f", currency, amount);
        }
    }

    // ========================================================================
    // 6. IMMUTABILITY (Değişmezlik)
    // ========================================================================

    // ✅ Immutable value object - thread-safe, güvenli paylaşım
    record Money(double amount, String currency) {
        // Compact constructor ile validation
        Money {
            if (amount < 0) throw new IllegalArgumentException("Amount cannot be negative");
            if (currency == null || currency.isBlank()) throw new IllegalArgumentException("Currency required");
        }

        // Yeni nesne döner, mevcut nesneyi değiştirmez
        Money add(Money other) {
            if (!this.currency.equals(other.currency)) {
                throw new IllegalArgumentException("Cannot add different currencies");
            }
            return new Money(this.amount + other.amount, this.currency);
        }

        Money subtract(Money other) {
            if (!this.currency.equals(other.currency)) {
                throw new IllegalArgumentException("Cannot subtract different currencies");
            }
            return new Money(this.amount - other.amount, this.currency);
        }

        Money multiply(double factor) {
            return new Money(this.amount * factor, this.currency);
        }
    }

    // ========================================================================
    // 7. CODE SMELLS VE REFACTORING
    // ========================================================================

    /**
     * Yaygın Code Smell'ler:
     *
     * 1. Long Method        → Extract Method
     * 2. Long Parameter List → Parameter Object / Builder
     * 3. Feature Envy        → Method'u ilgili sınıfa taşı
     * 4. Data Clumps         → Birlikte kullanılan verileri grupla
     * 5. Primitive Obsession → Value Object kullan
     * 6. Switch Statements   → Polymorphism ile değiştir
     * 7. Parallel Inheritance → Hierarchy'yi sadeleştir
     * 8. Comments            → Self-documenting code yaz
     * 9. Dead Code           → Sil
     * 10. Magic Numbers      → Named constants
     */

    // ❌ Magic Numbers
    static class BadConstants {
        double calculateShipping(double weight) {
            if (weight > 30) return 25.99;  // Bu sayılar ne?
            if (weight > 10) return 12.50;
            return 5.99;
        }
    }

    // ✅ Named Constants
    static class ShippingCalculator {
        private static final double HEAVY_WEIGHT_THRESHOLD_KG = 30.0;
        private static final double MEDIUM_WEIGHT_THRESHOLD_KG = 10.0;
        private static final double HEAVY_SHIPPING_COST = 25.99;
        private static final double MEDIUM_SHIPPING_COST = 12.50;
        private static final double LIGHT_SHIPPING_COST = 5.99;

        double calculateShipping(double weightKg) {
            if (weightKg > HEAVY_WEIGHT_THRESHOLD_KG) return HEAVY_SHIPPING_COST;
            if (weightKg > MEDIUM_WEIGHT_THRESHOLD_KG) return MEDIUM_SHIPPING_COST;
            return LIGHT_SHIPPING_COST;
        }
    }

    // ❌ Primitive Obsession → ✅ Value Object
    // Kötü: String email, String phone, String address
    // İyi: Email, PhoneNumber, Address value objects
    record Email(String value) {
        Email {
            if (value == null || !value.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                throw new IllegalArgumentException("Invalid email: " + value);
            }
        }
    }

    record PhoneNumber(String countryCode, String number) {
        PhoneNumber {
            if (number == null || number.length() < 7) {
                throw new IllegalArgumentException("Invalid phone number");
            }
        }

        @Override
        public String toString() {
            return "+" + countryCode + number;
        }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Clean Code Demo ===\n");

        // Clean Functions
        System.out.println("--- Clean Functions ---");
        OrderProcessor processor = new OrderProcessor();
        var items = List.of(
            new OrderItem("P1", "Laptop", 999.99, 1),
            new OrderItem("P2", "Mouse", 29.99, 2)
        );
        Order order = processor.processOrder("customer@example.com", items);
        System.out.println("  Order: " + order);

        // Optional & Error Handling
        System.out.println("\n--- Error Handling ---");
        UserRepository repo = new UserRepository();
        repo.findById("1").ifPresentOrElse(
            name -> System.out.println("  Found: " + name),
            () -> System.out.println("  Not found")
        );

        try {
            repo.findByIdOrThrow("99");
        } catch (UserNotFoundException e) {
            System.out.println("  Exception: " + e.getMessage());
        }

        // Guard Clauses
        System.out.println("\n--- Guard Clauses ---");
        var guard = new GoodGuardClauses();
        System.out.println("  " + guard.processRequest("data", true, true));
        System.out.println("  " + guard.processRequest("data", false, true));
        System.out.println("  " + guard.processRequest(null, true, true));

        // Immutability
        System.out.println("\n--- Immutability ---");
        Money price = new Money(100, "USD");
        Money tax = new Money(18, "USD");
        Money total = price.add(tax);
        System.out.println("  Price: " + price);
        System.out.println("  Tax: " + tax);
        System.out.println("  Total: " + total);

        // Value Objects
        System.out.println("\n--- Value Objects ---");
        Email email = new Email("senior@bootcamp.com");
        PhoneNumber phone = new PhoneNumber("90", "5551234567");
        System.out.println("  Email: " + email.value());
        System.out.println("  Phone: " + phone);

        // Money Formatting
        System.out.println("\n--- Money Formatting ---");
        System.out.println("  " + MoneyFormatter.format(1250.99));
        System.out.println("  " + MoneyFormatter.format(999.00, "USD"));
    }
}

