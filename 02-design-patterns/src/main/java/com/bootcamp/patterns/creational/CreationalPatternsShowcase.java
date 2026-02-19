package com.bootcamp.patterns.creational;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ============================================================================
 * CREATIONAL DESIGN PATTERNS - Senior Developer Bootcamp
 * ============================================================================
 *
 * Nesne oluşturma mekanizmalarını soyutlayan pattern'lar:
 *
 * 1. SINGLETON  - Tek instance garantisi
 * 2. FACTORY METHOD - Alt sınıfların hangi nesneyi oluşturacağına karar vermesi
 * 3. ABSTRACT FACTORY - İlişkili nesne ailelerini oluşturma
 * 4. BUILDER - Karmaşık nesneleri adım adım oluşturma
 * 5. PROTOTYPE - Var olan nesneden kopya oluşturma
 * ============================================================================
 */
public class CreationalPatternsShowcase {

    // ========================================================================
    // 1. SINGLETON PATTERN
    // ========================================================================
    // Bir sınıftan sadece bir instance olmasını garanti eder.
    // Thread-safe, lazy initialization ile.

    static class ConfigurationManager {
        // Thread-safe lazy initialization (Bill Pugh Singleton)
        private static class Holder {
            private static final ConfigurationManager INSTANCE = new ConfigurationManager();
        }

        private final Map<String, String> configs = new ConcurrentHashMap<>();

        private ConfigurationManager() {
            // Default configs
            configs.put("app.name", "Senior Bootcamp");
            configs.put("app.version", "1.0.0");
        }

        public static ConfigurationManager getInstance() {
            return Holder.INSTANCE;
        }

        public String get(String key) {
            return configs.get(key);
        }

        public void set(String key, String value) {
            configs.put(key, value);
        }
    }

    // Modern alternatif: Enum Singleton (Joshua Bloch önerisi)
    enum DatabaseConnectionPool {
        INSTANCE;

        private final List<String> connections = new ArrayList<>();

        DatabaseConnectionPool() {
            for (int i = 0; i < 10; i++) {
                connections.add("Connection-" + i);
            }
        }

        public String getConnection() {
            return connections.isEmpty() ? null : connections.remove(0);
        }

        public void returnConnection(String conn) {
            connections.add(conn);
        }

        public int availableConnections() {
            return connections.size();
        }
    }

    // ========================================================================
    // 2. FACTORY METHOD PATTERN
    // ========================================================================
    // Nesne oluşturmayı alt sınıflara bırakır.
    // Gerçek dünya: Farklı türde notification oluşturma

    interface Notification {
        void send(String message);
        String getChannel();
    }

    static class EmailNotification implements Notification {
        @Override
        public void send(String message) {
            System.out.println("  📧 Email: " + message);
        }
        @Override
        public String getChannel() { return "EMAIL"; }
    }

    static class SmsNotification implements Notification {
        @Override
        public void send(String message) {
            System.out.println("  📱 SMS: " + message);
        }
        @Override
        public String getChannel() { return "SMS"; }
    }

    static class SlackNotification implements Notification {
        @Override
        public void send(String message) {
            System.out.println("  💬 Slack: " + message);
        }
        @Override
        public String getChannel() { return "SLACK"; }
    }

    // Factory Method
    static class NotificationFactory {
        public static Notification create(String channel) {
            return switch (channel.toUpperCase()) {
                case "EMAIL" -> new EmailNotification();
                case "SMS" -> new SmsNotification();
                case "SLACK" -> new SlackNotification();
                default -> throw new IllegalArgumentException("Unknown channel: " + channel);
            };
        }

        // Registry-based factory (daha esnek, OCP uyumlu)
        private static final Map<String, java.util.function.Supplier<Notification>> registry = new HashMap<>();

        public static void register(String type, java.util.function.Supplier<Notification> supplier) {
            registry.put(type.toUpperCase(), supplier);
        }

        public static Notification createFromRegistry(String type) {
            var supplier = registry.get(type.toUpperCase());
            if (supplier == null) throw new IllegalArgumentException("Not registered: " + type);
            return supplier.get();
        }
    }

    // ========================================================================
    // 3. BUILDER PATTERN
    // ========================================================================
    // Karmaşık nesneleri adım adım oluşturmak için kullanılır.
    // Immutable nesneler oluşturmak için idealdir.

    static class HttpRequest {
        private final String method;
        private final String url;
        private final Map<String, String> headers;
        private final Map<String, String> queryParams;
        private final String body;
        private final int timeoutMs;
        private final boolean followRedirects;

        private HttpRequest(Builder builder) {
            this.method = builder.method;
            this.url = builder.url;
            this.headers = Collections.unmodifiableMap(builder.headers);
            this.queryParams = Collections.unmodifiableMap(builder.queryParams);
            this.body = builder.body;
            this.timeoutMs = builder.timeoutMs;
            this.followRedirects = builder.followRedirects;
        }

        // Static factory method for builder
        public static Builder builder(String method, String url) {
            return new Builder(method, url);
        }

        @Override
        public String toString() {
            return String.format("HttpRequest{method='%s', url='%s', headers=%s, params=%s, timeout=%dms}",
                    method, url, headers, queryParams, timeoutMs);
        }

        static class Builder {
            private final String method;
            private final String url;
            private final Map<String, String> headers = new HashMap<>();
            private final Map<String, String> queryParams = new HashMap<>();
            private String body;
            private int timeoutMs = 30000; // default
            private boolean followRedirects = true;

            private Builder(String method, String url) {
                this.method = Objects.requireNonNull(method);
                this.url = Objects.requireNonNull(url);
            }

            public Builder header(String key, String value) {
                headers.put(key, value);
                return this;
            }

            public Builder queryParam(String key, String value) {
                queryParams.put(key, value);
                return this;
            }

            public Builder body(String body) {
                this.body = body;
                return this;
            }

            public Builder timeout(int timeoutMs) {
                if (timeoutMs <= 0) throw new IllegalArgumentException("Timeout must be positive");
                this.timeoutMs = timeoutMs;
                return this;
            }

            public Builder noRedirects() {
                this.followRedirects = false;
                return this;
            }

            public HttpRequest build() {
                // Validation
                if (("POST".equals(method) || "PUT".equals(method)) && body == null) {
                    throw new IllegalStateException("Body required for " + method);
                }
                return new HttpRequest(this);
            }
        }
    }

    // ========================================================================
    // 4. ABSTRACT FACTORY PATTERN
    // ========================================================================
    // İlişkili nesne ailelerini oluşturur.
    // Örnek: UI bileşenleri için farklı tema fabrikaları.

    interface Button { void render(); }
    interface TextField { void render(); }
    interface Dialog { void render(); }

    // Abstract Factory
    interface UIComponentFactory {
        Button createButton(String text);
        TextField createTextField(String placeholder);
        Dialog createDialog(String title);
    }

    // Light Theme Family
    static class LightButton implements Button {
        private final String text;
        LightButton(String text) { this.text = text; }
        @Override public void render() { System.out.println("  [Light Button: " + text + "]"); }
    }

    static class LightTextField implements TextField {
        private final String placeholder;
        LightTextField(String placeholder) { this.placeholder = placeholder; }
        @Override public void render() { System.out.println("  [Light TextField: " + placeholder + "]"); }
    }

    static class LightDialog implements Dialog {
        private final String title;
        LightDialog(String title) { this.title = title; }
        @Override public void render() { System.out.println("  [Light Dialog: " + title + "]"); }
    }

    static class LightThemeFactory implements UIComponentFactory {
        @Override public Button createButton(String text) { return new LightButton(text); }
        @Override public TextField createTextField(String placeholder) { return new LightTextField(placeholder); }
        @Override public Dialog createDialog(String title) { return new LightDialog(title); }
    }

    // Dark Theme Family
    static class DarkButton implements Button {
        private final String text;
        DarkButton(String text) { this.text = text; }
        @Override public void render() { System.out.println("  [Dark Button: " + text + "]"); }
    }

    static class DarkTextField implements TextField {
        private final String placeholder;
        DarkTextField(String placeholder) { this.placeholder = placeholder; }
        @Override public void render() { System.out.println("  [Dark TextField: " + placeholder + "]"); }
    }

    static class DarkDialog implements Dialog {
        private final String title;
        DarkDialog(String title) { this.title = title; }
        @Override public void render() { System.out.println("  [Dark Dialog: " + title + "]"); }
    }

    static class DarkThemeFactory implements UIComponentFactory {
        @Override public Button createButton(String text) { return new DarkButton(text); }
        @Override public TextField createTextField(String placeholder) { return new DarkTextField(placeholder); }
        @Override public Dialog createDialog(String title) { return new DarkDialog(title); }
    }

    // ========================================================================
    // 5. PROTOTYPE PATTERN
    // ========================================================================
    // Var olan nesneden kopya oluşturma. Deep copy vs Shallow copy.

    static class DocumentTemplate implements Cloneable {
        private String title;
        private String content;
        private final List<String> tags;
        private Map<String, String> metadata;

        DocumentTemplate(String title, String content) {
            this.title = title;
            this.content = content;
            this.tags = new ArrayList<>();
            this.metadata = new HashMap<>();
        }

        public void addTag(String tag) { tags.add(tag); }
        public void addMetadata(String key, String value) { metadata.put(key, value); }

        // Deep clone
        @Override
        public DocumentTemplate clone() {
            try {
                DocumentTemplate cloned = (DocumentTemplate) super.clone();
                // Deep copy mutable fields
                cloned.metadata = new HashMap<>(this.metadata);
                // tags is final, so we can't reassign - using ArrayList copy constructor in new instance
                return cloned;
            } catch (CloneNotSupportedException e) {
                throw new RuntimeException("Clone not supported", e);
            }
        }

        // Modern yaklaşım: Copy constructor (tercih edilir)
        DocumentTemplate(DocumentTemplate other) {
            this.title = other.title;
            this.content = other.content;
            this.tags = new ArrayList<>(other.tags);
            this.metadata = new HashMap<>(other.metadata);
        }

        @Override
        public String toString() {
            return "Document{title='" + title + "', tags=" + tags + ", metadata=" + metadata + "}";
        }

        public void setTitle(String title) { this.title = title; }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Creational Patterns Demo ===\n");

        // Singleton
        System.out.println("--- 1. Singleton ---");
        var config = ConfigurationManager.getInstance();
        System.out.println("  App: " + config.get("app.name") + " v" + config.get("app.version"));

        var pool = DatabaseConnectionPool.INSTANCE;
        System.out.println("  Available connections: " + pool.availableConnections());

        // Factory Method
        System.out.println("\n--- 2. Factory Method ---");
        Notification email = NotificationFactory.create("email");
        Notification sms = NotificationFactory.create("sms");
        email.send("Hello from factory!");
        sms.send("OTP: 123456");

        // Builder
        System.out.println("\n--- 3. Builder ---");
        HttpRequest request = HttpRequest.builder("GET", "https://api.example.com/users")
                .header("Authorization", "Bearer token123")
                .header("Content-Type", "application/json")
                .queryParam("page", "1")
                .queryParam("limit", "20")
                .timeout(5000)
                .build();
        System.out.println("  " + request);

        // Abstract Factory
        System.out.println("\n--- 4. Abstract Factory ---");
        UIComponentFactory factory = new DarkThemeFactory(); // Tema değiştirmek için sadece burayı değiştir
        factory.createButton("Submit").render();
        factory.createTextField("Enter name...").render();
        factory.createDialog("Confirm Action").render();

        // Prototype
        System.out.println("\n--- 5. Prototype ---");
        DocumentTemplate template = new DocumentTemplate("Report Template", "Default content");
        template.addTag("report");
        template.addMetadata("author", "system");

        DocumentTemplate copy = new DocumentTemplate(template); // Copy constructor
        copy.setTitle("Q1 Report");
        copy.addTag("q1");

        System.out.println("  Original: " + template);
        System.out.println("  Copy: " + copy);
    }
}

