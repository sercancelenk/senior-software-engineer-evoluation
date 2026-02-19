package com.bootcamp.oop.solid;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ============================================================================
 * SOLID PRENSİPLERİ - Senior Developer Bootcamp
 * ============================================================================
 *
 * SOLID, Robert C. Martin tarafından ortaya konmuş 5 temel OOP prensibidir.
 * Bu prensipleri uygulamak kodunuzu:
 * - Daha okunabilir
 * - Daha test edilebilir
 * - Daha bakım yapılabilir
 * - Daha genişletilebilir yapar.
 *
 * S - Single Responsibility Principle (Tek Sorumluluk)
 * O - Open/Closed Principle (Açık/Kapalı)
 * L - Liskov Substitution Principle (Liskov Yerine Geçme)
 * I - Interface Segregation Principle (Arayüz Ayrımı)
 * D - Dependency Inversion Principle (Bağımlılık Tersine Çevirme)
 * ============================================================================
 */
public class SolidPrinciplesShowcase {

    // ========================================================================
    // 1. SINGLE RESPONSIBILITY PRINCIPLE (SRP)
    // ========================================================================
    // Bir sınıf yalnızca bir nedenden dolayı değişmelidir.
    // Her sınıfın tek bir sorumluluğu olmalıdır.

    // ❌ YANLIŞ: Bir sınıf birden fazla sorumluluk taşıyor
    static class BadUserService {
        public void createUser(String name, String email) {
            // Kullanıcı oluşturma
            // Veritabanına kaydetme
            // Email gönderme
            // Log tutma
            // Hepsi tek sınıfta - SRP ihlali!
        }
    }

    // ✅ DOĞRU: Her sınıf tek bir sorumluluk taşır
    record User(String id, String name, String email) {}

    interface UserRepository {
        void save(User user);
        Optional<User> findById(String id);
    }

    interface EmailService {
        void sendWelcomeEmail(User user);
    }

    interface AuditLogger {
        void logUserCreation(User user);
    }

    static class UserService {
        private final UserRepository userRepository;
        private final EmailService emailService;
        private final AuditLogger auditLogger;

        UserService(UserRepository userRepository, EmailService emailService, AuditLogger auditLogger) {
            this.userRepository = userRepository;
            this.emailService = emailService;
            this.auditLogger = auditLogger;
        }

        public User createUser(String name, String email) {
            User user = new User(UUID.randomUUID().toString(), name, email);
            userRepository.save(user);           // Sadece persistence
            emailService.sendWelcomeEmail(user);  // Sadece email
            auditLogger.logUserCreation(user);    // Sadece loglama
            return user;
        }
    }

    // ========================================================================
    // 2. OPEN/CLOSED PRINCIPLE (OCP)
    // ========================================================================
    // Sınıflar genişlemeye açık, değişikliğe kapalı olmalıdır.
    // Yeni davranış eklemek için mevcut kodu değiştirmek yerine genişletmeliyiz.

    // ❌ YANLIŞ: Yeni ödeme yöntemi eklemek için mevcut kodu değiştirmek gerekiyor
    static class BadPaymentProcessor {
        public double processPayment(String type, double amount) {
            if ("credit_card".equals(type)) {
                return amount * 1.02; // %2 komisyon
            } else if ("paypal".equals(type)) {
                return amount * 1.03; // %3 komisyon
            }
            // Her yeni ödeme yöntemi için if-else eklemek gerekiyor - OCP ihlali!
            throw new IllegalArgumentException("Unknown payment type: " + type);
        }
    }

    // ✅ DOĞRU: Strategy pattern ile genişlemeye açık tasarım
    interface PaymentStrategy {
        double calculateFee(double amount);
        String getPaymentType();
    }

    static class CreditCardPayment implements PaymentStrategy {
        @Override
        public double calculateFee(double amount) {
            return amount * 0.02;
        }

        @Override
        public String getPaymentType() {
            return "CREDIT_CARD";
        }
    }

    static class PayPalPayment implements PaymentStrategy {
        @Override
        public double calculateFee(double amount) {
            return amount * 0.03;
        }

        @Override
        public String getPaymentType() {
            return "PAYPAL";
        }
    }

    // Yeni ödeme yöntemi eklemek için sadece yeni sınıf oluştur - mevcut koda dokunma!
    static class CryptoPayment implements PaymentStrategy {
        @Override
        public double calculateFee(double amount) {
            return amount * 0.01;
        }

        @Override
        public String getPaymentType() {
            return "CRYPTO";
        }
    }

    static class PaymentProcessor {
        private final Map<String, PaymentStrategy> strategies = new HashMap<>();

        public void registerStrategy(PaymentStrategy strategy) {
            strategies.put(strategy.getPaymentType(), strategy);
        }

        public double processPayment(String type, double amount) {
            PaymentStrategy strategy = strategies.get(type);
            if (strategy == null) {
                throw new IllegalArgumentException("No strategy found for: " + type);
            }
            double fee = strategy.calculateFee(amount);
            return amount + fee;
        }
    }

    // ========================================================================
    // 3. LISKOV SUBSTITUTION PRINCIPLE (LSP)
    // ========================================================================
    // Alt sınıflar, üst sınıfların yerine geçebilmelidir.
    // Alt sınıf, üst sınıfın davranışını bozmamalıdır.

    // ❌ YANLIŞ: Kare, dikdörtgenin davranışını bozuyor
    static class Rectangle {
        protected int width;
        protected int height;

        public void setWidth(int width) { this.width = width; }
        public void setHeight(int height) { this.height = height; }
        public int getArea() { return width * height; }
    }

    static class Square extends Rectangle {
        @Override
        public void setWidth(int width) {
            this.width = width;
            this.height = width; // LSP ihlali! Üst sınıfın beklenen davranışını bozuyor
        }

        @Override
        public void setHeight(int height) {
            this.width = height;
            this.height = height; // LSP ihlali!
        }
    }

    // ✅ DOĞRU: Ortak interface üzerinden tasarım
    interface Shape {
        double area();
        double perimeter();
    }

    record RectangleShape(double width, double height) implements Shape {
        @Override
        public double area() { return width * height; }

        @Override
        public double perimeter() { return 2 * (width + height); }
    }

    record SquareShape(double side) implements Shape {
        @Override
        public double area() { return side * side; }

        @Override
        public double perimeter() { return 4 * side; }
    }

    record CircleShape(double radius) implements Shape {
        @Override
        public double area() { return Math.PI * radius * radius; }

        @Override
        public double perimeter() { return 2 * Math.PI * radius; }
    }

    // Artık her Shape birbirinin yerine kullanılabilir
    static double totalArea(List<Shape> shapes) {
        return shapes.stream().mapToDouble(Shape::area).sum();
    }

    // ========================================================================
    // 4. INTERFACE SEGREGATION PRINCIPLE (ISP)
    // ========================================================================
    // İstemciler kullanmadıkları arayüzlere bağımlı olmamalıdır.
    // Büyük arayüzler küçük, spesifik arayüzlere bölünmelidir.

    // ❌ YANLIŞ: Çok büyük bir arayüz - tüm istemciler tüm metotları implemente etmek zorunda
    interface BadWorker {
        void work();
        void eat();
        void sleep();
        void attendMeeting();
        void writeReport();
    }

    // ✅ DOĞRU: Küçük, spesifik arayüzler
    interface Workable {
        void work();
    }

    interface Feedable {
        void eat();
    }

    interface Reportable {
        void writeReport();
    }

    interface MeetingAttendable {
        void attendMeeting();
    }

    // Her sınıf sadece ihtiyaç duyduğu arayüzleri implemente eder
    static class SeniorDeveloper implements Workable, Feedable, Reportable, MeetingAttendable {
        @Override public void work() { System.out.println("Coding complex features"); }
        @Override public void eat() { System.out.println("Having lunch"); }
        @Override public void writeReport() { System.out.println("Writing sprint report"); }
        @Override public void attendMeeting() { System.out.println("Attending design review"); }
    }

    static class Robot implements Workable {
        @Override public void work() { System.out.println("Performing automated tasks"); }
        // Robot yemek yemez, raporlamaz - sadece çalışır!
    }

    // ========================================================================
    // 5. DEPENDENCY INVERSION PRINCIPLE (DIP)
    // ========================================================================
    // Üst seviye modüller alt seviye modüllere bağımlı olmamalıdır.
    // Her ikisi de soyutlamalara bağımlı olmalıdır.

    // ❌ YANLIŞ: Üst seviye sınıf, alt seviye sınıfa doğrudan bağımlı
    static class MySQLDatabase {
        public void save(String data) {
            System.out.println("Saving to MySQL: " + data);
        }
    }

    static class BadOrderService {
        private final MySQLDatabase database = new MySQLDatabase(); // Somut bağımlılık - DIP ihlali!

        public void createOrder(String order) {
            database.save(order);
        }
    }

    // ✅ DOĞRU: Soyutlamaya bağımlılık
    interface Database {
        void save(String data);
        Optional<String> findById(String id);
    }

    static class MySQLDatabaseImpl implements Database {
        @Override
        public void save(String data) {
            System.out.println("Saving to MySQL: " + data);
        }

        @Override
        public Optional<String> findById(String id) {
            return Optional.of("MySQL data for " + id);
        }
    }

    static class PostgreSQLDatabaseImpl implements Database {
        @Override
        public void save(String data) {
            System.out.println("Saving to PostgreSQL: " + data);
        }

        @Override
        public Optional<String> findById(String id) {
            return Optional.of("PostgreSQL data for " + id);
        }
    }

    static class OrderService {
        private final Database database; // Soyutlamaya bağımlı!

        OrderService(Database database) { // Constructor injection
            this.database = database;
        }

        public void createOrder(String order) {
            database.save(order);
        }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== SOLID Principles Demo ===\n");

        // OCP Demo
        System.out.println("--- Open/Closed Principle ---");
        PaymentProcessor processor = new PaymentProcessor();
        processor.registerStrategy(new CreditCardPayment());
        processor.registerStrategy(new PayPalPayment());
        processor.registerStrategy(new CryptoPayment());

        System.out.println("Credit Card $100: $" + processor.processPayment("CREDIT_CARD", 100));
        System.out.println("PayPal $100: $" + processor.processPayment("PAYPAL", 100));
        System.out.println("Crypto $100: $" + processor.processPayment("CRYPTO", 100));

        // LSP Demo
        System.out.println("\n--- Liskov Substitution Principle ---");
        List<Shape> shapes = List.of(
            new RectangleShape(5, 10),
            new SquareShape(7),
            new CircleShape(3)
        );
        System.out.println("Total Area: " + totalArea(shapes));

        // DIP Demo
        System.out.println("\n--- Dependency Inversion Principle ---");
        OrderService mysqlService = new OrderService(new MySQLDatabaseImpl());
        OrderService pgService = new OrderService(new PostgreSQLDatabaseImpl());
        mysqlService.createOrder("Order-001");
        pgService.createOrder("Order-002");
    }
}

