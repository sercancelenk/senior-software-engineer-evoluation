package com.bootcamp.oop.pillars;

import java.util.*;

/**
 * ============================================================================
 * OOP'NİN 4 TEMELİ (Four Pillars of OOP) - Senior Developer Bootcamp
 * ============================================================================
 *
 * 1. ENCAPSULATION (Kapsülleme)
 *    - Veriyi ve davranışı bir arada tutma
 *    - İç detayları gizleme (Information Hiding)
 *    - Access modifiers ile erişim kontrolü
 *
 * 2. INHERITANCE (Kalıtım)
 *    - Kod tekrarını önleme
 *    - "is-a" ilişkisi
 *    - Method overriding
 *    - Java'da single inheritance (interface ile multiple)
 *
 * 3. POLYMORPHISM (Çok Biçimlilik)
 *    - Compile-time (Method Overloading)
 *    - Runtime (Method Overriding)
 *    - Interface-based polymorphism
 *
 * 4. ABSTRACTION (Soyutlama)
 *    - Karmaşıklığı gizleme
 *    - Abstract classes ve interfaces
 *    - Kontrat tanımlama
 * ============================================================================
 */
public class OopPillarsShowcase {

    // ========================================================================
    // 1. ENCAPSULATION
    // ========================================================================

    /**
     * Encapsulation: Veriyi private yapıp, kontrollü erişim sağlama.
     * Invariant'ları koruma altına alma.
     */
    static class BankAccount {
        private String accountNumber;
        private double balance;
        private final List<String> transactionHistory = new ArrayList<>();

        public BankAccount(String accountNumber, double initialBalance) {
            if (initialBalance < 0) {
                throw new IllegalArgumentException("Initial balance cannot be negative");
            }
            this.accountNumber = accountNumber;
            this.balance = initialBalance;
            addTransaction("Account created with balance: " + initialBalance);
        }

        // Kontrollü erişim - validation ile
        public void deposit(double amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("Deposit amount must be positive");
            }
            balance += amount;
            addTransaction("Deposited: " + amount);
        }

        public void withdraw(double amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("Withdrawal amount must be positive");
            }
            if (amount > balance) {
                throw new IllegalStateException("Insufficient funds. Balance: " + balance);
            }
            balance -= amount;
            addTransaction("Withdrawn: " + amount);
        }

        // Read-only erişim
        public double getBalance() {
            return balance;
        }

        // Defensive copy - dışarıdan modifikasyon engellenir
        public List<String> getTransactionHistory() {
            return Collections.unmodifiableList(transactionHistory);
        }

        private void addTransaction(String description) {
            transactionHistory.add(java.time.LocalDateTime.now() + " - " + description);
        }
    }

    // ========================================================================
    // 2. INHERITANCE + 3. POLYMORPHISM
    // ========================================================================

    /**
     * Abstract class ile ortak davranış ve polimorfizm.
     * Template Method Pattern doğal olarak ortaya çıkar.
     */
    static abstract class Notification {
        private final String recipient;
        private final String message;

        protected Notification(String recipient, String message) {
            this.recipient = recipient;
            this.message = message;
        }

        // Template Method - algoritmanın iskeleti
        public final void send() {
            validate();
            String formatted = formatMessage();
            doSend(formatted);
            logDelivery();
        }

        private void validate() {
            if (recipient == null || recipient.isBlank()) {
                throw new IllegalArgumentException("Recipient cannot be empty");
            }
            if (message == null || message.isBlank()) {
                throw new IllegalArgumentException("Message cannot be empty");
            }
        }

        // Alt sınıflar bu metotları override eder - Polymorphism
        protected abstract String formatMessage();
        protected abstract void doSend(String formattedMessage);

        // Hook method - isteğe bağlı override
        protected void logDelivery() {
            System.out.println("  [LOG] Notification sent to: " + recipient);
        }

        protected String getRecipient() { return recipient; }
        protected String getMessage() { return message; }
    }

    static class EmailNotification extends Notification {
        private final String subject;

        EmailNotification(String recipient, String message, String subject) {
            super(recipient, message);
            this.subject = subject;
        }

        @Override
        protected String formatMessage() {
            return String.format("<html><body><h2>%s</h2><p>%s</p></body></html>",
                    subject, getMessage());
        }

        @Override
        protected void doSend(String formattedMessage) {
            System.out.println("  📧 Email sent to " + getRecipient());
            System.out.println("  Subject: " + subject);
        }
    }

    static class SmsNotification extends Notification {
        SmsNotification(String recipient, String message) {
            super(recipient, message);
        }

        @Override
        protected String formatMessage() {
            String msg = getMessage();
            // SMS 160 karakter limiti
            return msg.length() > 160 ? msg.substring(0, 157) + "..." : msg;
        }

        @Override
        protected void doSend(String formattedMessage) {
            System.out.println("  📱 SMS sent to " + getRecipient() + ": " + formattedMessage);
        }
    }

    static class PushNotification extends Notification {
        private final String deviceToken;

        PushNotification(String recipient, String message, String deviceToken) {
            super(recipient, message);
            this.deviceToken = deviceToken;
        }

        @Override
        protected String formatMessage() {
            return "{\"title\":\"Notification\",\"body\":\"" + getMessage() + "\"}";
        }

        @Override
        protected void doSend(String formattedMessage) {
            System.out.println("  🔔 Push sent to device " + deviceToken);
        }

        @Override
        protected void logDelivery() {
            super.logDelivery();
            System.out.println("  [LOG] Device token: " + deviceToken);
        }
    }

    // ========================================================================
    // 4. ABSTRACTION
    // ========================================================================

    /**
     * Abstraction: Karmaşık implementasyonu basit bir interface arkasına gizleme.
     * İstemci sadece "ne" yapılacağını bilir, "nasıl" yapılacağını bilmez.
     */
    interface DataExporter {
        void export(List<Map<String, Object>> data, String destination);
        String getFormat();
    }

    static class CsvExporter implements DataExporter {
        @Override
        public void export(List<Map<String, Object>> data, String destination) {
            System.out.println("  Exporting " + data.size() + " records to CSV: " + destination);
            // CSV formatında dosyaya yazma detayları gizli
        }

        @Override
        public String getFormat() { return "CSV"; }
    }

    static class JsonExporter implements DataExporter {
        @Override
        public void export(List<Map<String, Object>> data, String destination) {
            System.out.println("  Exporting " + data.size() + " records to JSON: " + destination);
            // JSON serialize detayları gizli
        }

        @Override
        public String getFormat() { return "JSON"; }
    }

    static class ExcelExporter implements DataExporter {
        @Override
        public void export(List<Map<String, Object>> data, String destination) {
            System.out.println("  Exporting " + data.size() + " records to Excel: " + destination);
            // Apache POI detayları gizli
        }

        @Override
        public String getFormat() { return "EXCEL"; }
    }

    // İstemci kodu - implementasyon detaylarını bilmesine gerek yok
    static class ReportGenerator {
        private final DataExporter exporter;

        ReportGenerator(DataExporter exporter) {
            this.exporter = exporter;
        }

        public void generateReport(List<Map<String, Object>> data) {
            System.out.println("  Generating report in " + exporter.getFormat() + " format...");
            exporter.export(data, "/reports/output." + exporter.getFormat().toLowerCase());
        }
    }

    // ========================================================================
    // JAVA 17+ MODERN OOP ÖZELLİKLERİ
    // ========================================================================

    // Sealed classes - kalıtımı kontrol etme (Java 17+)
    sealed interface PaymentResult permits PaymentSuccess, PaymentFailure, PaymentPending {}

    record PaymentSuccess(String transactionId, double amount) implements PaymentResult {}
    record PaymentFailure(String errorCode, String message) implements PaymentResult {}
    record PaymentPending(String transactionId, String reason) implements PaymentResult {}

    // Pattern matching ile switch (Java 21+)
    static String handlePaymentResult(PaymentResult result) {
        return switch (result) {
            case PaymentSuccess s -> "✅ Payment successful: " + s.transactionId() + " ($" + s.amount() + ")";
            case PaymentFailure f -> "❌ Payment failed: " + f.errorCode() + " - " + f.message();
            case PaymentPending p -> "⏳ Payment pending: " + p.reason();
        };
    }

    // ========================================================================
    // COMPOSITION OVER INHERITANCE
    // ========================================================================
    // Senior bir developer inheritance yerine composition tercih etmeyi bilmelidir.

    interface Flyable { void fly(); }
    interface Swimmable { void swim(); }
    interface Walkable { void walk(); }

    // Composition ile esneklik
    static class Duck implements Flyable, Swimmable, Walkable {
        private final FlyBehavior flyBehavior;
        private final SwimBehavior swimBehavior;

        Duck(FlyBehavior flyBehavior, SwimBehavior swimBehavior) {
            this.flyBehavior = flyBehavior;
            this.swimBehavior = swimBehavior;
        }

        @Override public void fly() { flyBehavior.performFly(); }
        @Override public void swim() { swimBehavior.performSwim(); }
        @Override public void walk() { System.out.println("Walking..."); }
    }

    interface FlyBehavior { void performFly(); }
    interface SwimBehavior { void performSwim(); }

    static class NormalFly implements FlyBehavior {
        @Override public void performFly() { System.out.println("  Flying normally"); }
    }

    static class FastSwim implements SwimBehavior {
        @Override public void performSwim() { System.out.println("  Swimming fast"); }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== OOP Pillars Demo ===\n");

        // Encapsulation Demo
        System.out.println("--- 1. Encapsulation ---");
        BankAccount account = new BankAccount("TR001", 1000);
        account.deposit(500);
        account.withdraw(200);
        System.out.println("Balance: " + account.getBalance());
        System.out.println("History: " + account.getTransactionHistory());

        // Polymorphism Demo
        System.out.println("\n--- 2. Polymorphism ---");
        List<Notification> notifications = List.of(
            new EmailNotification("user@example.com", "Welcome!", "Hello"),
            new SmsNotification("+905551234567", "Your OTP: 123456"),
            new PushNotification("user@example.com", "New message!", "device-token-xyz")
        );
        notifications.forEach(Notification::send);

        // Abstraction Demo
        System.out.println("\n--- 3. Abstraction ---");
        var data = List.of(Map.<String, Object>of("name", "John", "age", 30));
        new ReportGenerator(new CsvExporter()).generateReport(data);
        new ReportGenerator(new JsonExporter()).generateReport(data);
        new ReportGenerator(new ExcelExporter()).generateReport(data);

        // Modern Java OOP
        System.out.println("\n--- 4. Modern Java (Sealed + Pattern Matching) ---");
        List<PaymentResult> results = List.of(
            new PaymentSuccess("TXN-001", 150.0),
            new PaymentFailure("ERR-402", "Insufficient funds"),
            new PaymentPending("TXN-002", "Awaiting bank confirmation")
        );
        results.stream().map(OopPillarsShowcase::handlePaymentResult).forEach(System.out::println);

        // Composition
        System.out.println("\n--- 5. Composition over Inheritance ---");
        Duck duck = new Duck(new NormalFly(), new FastSwim());
        duck.fly();
        duck.swim();
        duck.walk();
    }
}

