package com.bootcamp.patterns.structural;

import java.util.*;
import java.util.function.Function;

/**
 * ============================================================================
 * STRUCTURAL DESIGN PATTERNS - Senior Developer Bootcamp
 * ============================================================================
 *
 * Sınıflar ve nesneler arasındaki ilişkileri organize eden pattern'lar:
 *
 * 1. ADAPTER    - Uyumsuz arayüzleri uyumlu hale getirir
 * 2. DECORATOR  - Nesnelere dinamik olarak yeni davranış ekler
 * 3. PROXY      - Bir nesneye erişimi kontrol eder
 * 4. FACADE     - Karmaşık alt sisteme basit bir arayüz sunar
 * 5. COMPOSITE  - Nesneleri ağaç yapısında organize eder
 * ============================================================================
 */
public class StructuralPatternsShowcase {

    // ========================================================================
    // 1. ADAPTER PATTERN
    // ========================================================================
    // Uyumsuz arayüzleri uyumlu hale getirmek için kullanılır.
    // Gerçek dünya: Farklı ödeme servislerini ortak interface'e adapte etme

    interface PaymentGateway {
        PaymentResponse processPayment(double amount, String currency);
    }

    record PaymentResponse(boolean success, String transactionId, String message) {}

    // Legacy Stripe API (farklı interface'e sahip)
    static class LegacyStripeApi {
        public Map<String, Object> charge(int amountInCents, String cur) {
            return Map.of("status", "succeeded", "id", "ch_" + UUID.randomUUID().toString().substring(0, 8));
        }
    }

    // Adapter: Legacy API'yi yeni interface'e adapte eder
    static class StripeAdapter implements PaymentGateway {
        private final LegacyStripeApi stripeApi;

        StripeAdapter(LegacyStripeApi stripeApi) {
            this.stripeApi = stripeApi;
        }

        @Override
        public PaymentResponse processPayment(double amount, String currency) {
            // Amount'u cent'e çevir (API'nin beklediği format)
            int amountInCents = (int) (amount * 100);
            Map<String, Object> result = stripeApi.charge(amountInCents, currency);
            boolean success = "succeeded".equals(result.get("status"));
            return new PaymentResponse(success, (String) result.get("id"), "Stripe: " + result.get("status"));
        }
    }

    // ========================================================================
    // 2. DECORATOR PATTERN
    // ========================================================================
    // Nesnelere dinamik olarak yeni davranış ekler.
    // java.io kütüphanesinin temel tasarım yaklaşımıdır.

    interface DataSource {
        void writeData(String data);
        String readData();
    }

    static class FileDataSource implements DataSource {
        private String data = "";

        @Override
        public void writeData(String data) {
            this.data = data;
            System.out.println("  [File] Writing raw data");
        }

        @Override
        public String readData() {
            System.out.println("  [File] Reading raw data");
            return data;
        }
    }

    // Base Decorator
    static abstract class DataSourceDecorator implements DataSource {
        protected final DataSource wrappee;

        DataSourceDecorator(DataSource wrappee) {
            this.wrappee = wrappee;
        }
    }

    // Encryption Decorator
    static class EncryptionDecorator extends DataSourceDecorator {
        EncryptionDecorator(DataSource wrappee) { super(wrappee); }

        @Override
        public void writeData(String data) {
            String encrypted = encrypt(data);
            System.out.println("  [Encryption] Encrypting data");
            wrappee.writeData(encrypted);
        }

        @Override
        public String readData() {
            String data = wrappee.readData();
            System.out.println("  [Encryption] Decrypting data");
            return decrypt(data);
        }

        private String encrypt(String data) {
            return Base64.getEncoder().encodeToString(data.getBytes());
        }

        private String decrypt(String data) {
            return new String(Base64.getDecoder().decode(data));
        }
    }

    // Compression Decorator
    static class CompressionDecorator extends DataSourceDecorator {
        CompressionDecorator(DataSource wrappee) { super(wrappee); }

        @Override
        public void writeData(String data) {
            System.out.println("  [Compression] Compressing data (original: " + data.length() + " chars)");
            wrappee.writeData(data); // Simplified
        }

        @Override
        public String readData() {
            String data = wrappee.readData();
            System.out.println("  [Compression] Decompressing data");
            return data;
        }
    }

    // Logging Decorator
    static class LoggingDecorator extends DataSourceDecorator {
        LoggingDecorator(DataSource wrappee) { super(wrappee); }

        @Override
        public void writeData(String data) {
            System.out.println("  [Log] Write operation started at " + java.time.Instant.now());
            wrappee.writeData(data);
            System.out.println("  [Log] Write operation completed");
        }

        @Override
        public String readData() {
            System.out.println("  [Log] Read operation started");
            String data = wrappee.readData();
            System.out.println("  [Log] Read operation completed");
            return data;
        }
    }

    // ========================================================================
    // 3. PROXY PATTERN
    // ========================================================================
    // Nesneye erişimi kontrol eder: Lazy loading, caching, access control, logging

    interface UserService {
        String getUserProfile(String userId);
        void updateProfile(String userId, String data);
    }

    static class RealUserService implements UserService {
        @Override
        public String getUserProfile(String userId) {
            // Simulate expensive database call
            System.out.println("  [DB] Fetching user profile from database...");
            return "{\"id\":\"" + userId + "\",\"name\":\"John Doe\"}";
        }

        @Override
        public void updateProfile(String userId, String data) {
            System.out.println("  [DB] Updating profile in database...");
        }
    }

    // Caching Proxy
    static class CachingUserServiceProxy implements UserService {
        private final UserService realService;
        private final Map<String, String> cache = new HashMap<>();

        CachingUserServiceProxy(UserService realService) {
            this.realService = realService;
        }

        @Override
        public String getUserProfile(String userId) {
            if (cache.containsKey(userId)) {
                System.out.println("  [Cache] HIT - Returning cached profile");
                return cache.get(userId);
            }
            System.out.println("  [Cache] MISS - Fetching from real service");
            String profile = realService.getUserProfile(userId);
            cache.put(userId, profile);
            return profile;
        }

        @Override
        public void updateProfile(String userId, String data) {
            realService.updateProfile(userId, data);
            cache.remove(userId); // Invalidate cache
            System.out.println("  [Cache] Invalidated cache for user: " + userId);
        }
    }

    // ========================================================================
    // 4. FACADE PATTERN
    // ========================================================================
    // Karmaşık alt sisteme basit bir arayüz sunar.
    // Gerçek dünya: E-ticaret sipariş oluşturma

    static class InventoryService {
        public boolean checkStock(String productId, int quantity) {
            System.out.println("  [Inventory] Checking stock for " + productId);
            return true;
        }

        public void reserveStock(String productId, int quantity) {
            System.out.println("  [Inventory] Reserved " + quantity + " units of " + productId);
        }
    }

    static class PaymentService {
        public boolean processPayment(String userId, double amount) {
            System.out.println("  [Payment] Processing $" + amount + " for user " + userId);
            return true;
        }
    }

    static class ShippingService {
        public String createShipment(String orderId, String address) {
            System.out.println("  [Shipping] Created shipment for order " + orderId);
            return "SHIP-" + orderId;
        }
    }

    static class NotificationService {
        public void sendOrderConfirmation(String userId, String orderId) {
            System.out.println("  [Notification] Order confirmation sent to " + userId);
        }
    }

    // FACADE - Karmaşık alt sistemi basit bir metotla sarmallar
    static class OrderFacade {
        private final InventoryService inventory = new InventoryService();
        private final PaymentService payment = new PaymentService();
        private final ShippingService shipping = new ShippingService();
        private final NotificationService notification = new NotificationService();

        /**
         * Tek bir metot çağrısı ile karmaşık sipariş sürecini yönetir.
         * İstemcinin alt sistemleri bilmesine gerek yoktur.
         */
        public String placeOrder(String userId, String productId, int quantity,
                                 double amount, String address) {
            System.out.println("  === Starting Order Process ===");

            // 1. Stok kontrol
            if (!inventory.checkStock(productId, quantity)) {
                throw new IllegalStateException("Out of stock!");
            }
            inventory.reserveStock(productId, quantity);

            // 2. Ödeme
            if (!payment.processPayment(userId, amount)) {
                throw new IllegalStateException("Payment failed!");
            }

            // 3. Kargo
            String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 6);
            shipping.createShipment(orderId, address);

            // 4. Bildirim
            notification.sendOrderConfirmation(userId, orderId);

            System.out.println("  === Order Complete: " + orderId + " ===");
            return orderId;
        }
    }

    // ========================================================================
    // 5. COMPOSITE PATTERN
    // ========================================================================
    // Nesneleri ağaç yapısında organize eder.
    // Tekil ve bileşik nesneleri aynı şekilde işler.

    interface FileSystemItem {
        String getName();
        long getSize();
        void display(String indent);
    }

    static class File implements FileSystemItem {
        private final String name;
        private final long size;

        File(String name, long size) {
            this.name = name;
            this.size = size;
        }

        @Override public String getName() { return name; }
        @Override public long getSize() { return size; }
        @Override public void display(String indent) {
            System.out.println(indent + "📄 " + name + " (" + size + " KB)");
        }
    }

    static class Directory implements FileSystemItem {
        private final String name;
        private final List<FileSystemItem> children = new ArrayList<>();

        Directory(String name) { this.name = name; }

        public void add(FileSystemItem item) { children.add(item); }
        public void remove(FileSystemItem item) { children.remove(item); }

        @Override public String getName() { return name; }

        @Override
        public long getSize() {
            return children.stream().mapToLong(FileSystemItem::getSize).sum();
        }

        @Override
        public void display(String indent) {
            System.out.println(indent + "📁 " + name + " (" + getSize() + " KB)");
            children.forEach(child -> child.display(indent + "  "));
        }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Structural Patterns Demo ===\n");

        // Adapter
        System.out.println("--- 1. Adapter ---");
        PaymentGateway stripe = new StripeAdapter(new LegacyStripeApi());
        PaymentResponse response = stripe.processPayment(99.99, "USD");
        System.out.println("  Result: " + response);

        // Decorator - Katmanlı dekorasyon
        System.out.println("\n--- 2. Decorator ---");
        DataSource source = new LoggingDecorator(
            new EncryptionDecorator(
                new CompressionDecorator(
                    new FileDataSource()
                )
            )
        );
        source.writeData("Sensitive user data");
        System.out.println("  ---");
        String result = source.readData();
        System.out.println("  Final data: " + result);

        // Proxy
        System.out.println("\n--- 3. Proxy ---");
        UserService service = new CachingUserServiceProxy(new RealUserService());
        service.getUserProfile("user-1"); // Cache MISS
        service.getUserProfile("user-1"); // Cache HIT
        service.updateProfile("user-1", "new data"); // Invalidates cache
        service.getUserProfile("user-1"); // Cache MISS again

        // Facade
        System.out.println("\n--- 4. Facade ---");
        OrderFacade orderFacade = new OrderFacade();
        String orderId = orderFacade.placeOrder("user-1", "PROD-001", 2, 199.99, "Istanbul, Turkey");
        System.out.println("  Order ID: " + orderId);

        // Composite
        System.out.println("\n--- 5. Composite ---");
        Directory root = new Directory("project");
        Directory src = new Directory("src");
        Directory test = new Directory("test");

        src.add(new File("Main.java", 15));
        src.add(new File("Service.java", 25));
        test.add(new File("MainTest.java", 10));

        root.add(src);
        root.add(test);
        root.add(new File("pom.xml", 5));
        root.add(new File("README.md", 3));

        root.display("");
    }
}

