package com.bootcamp.observability;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * ============================================================================
 * OBSERVABILITY, LOGGING & ALERTS - Senior Developer Bootcamp
 * ============================================================================
 *
 * OBSERVABILITY'NİN 3 SÜTUNU:
 * ┌───────────────────────────────────────────────────────────────────┐
 * │ 1. LOGS    - Ne oldu? (Structured logging, ELK Stack)           │
 * │ 2. METRICS - Ne kadar? (Prometheus, Grafana, Micrometer)        │
 * │ 3. TRACES  - Nerede? (Jaeger, Zipkin, OpenTelemetry)            │
 * └───────────────────────────────────────────────────────────────────┘
 *
 * LOGGING BEST PRACTICES:
 * - Structured logging (JSON format)
 * - Log levels: TRACE < DEBUG < INFO < WARN < ERROR
 * - MDC (Mapped Diagnostic Context) ile correlation
 * - Sensitive data LOGLAMA!
 * - Log aggregation (ELK: Elasticsearch, Logstash, Kibana)
 *
 * METRICS TYPES:
 * - Counter    : Sadece artan sayaç (request_count)
 * - Gauge      : Yükselip alçalan değer (active_connections)
 * - Histogram  : Dağılım (response_time_seconds)
 * - Timer      : Süre ölçümü
 *
 * ALERTING:
 * - SLI (Service Level Indicator): Ölçülen metrik
 * - SLO (Service Level Objective): Hedef (%99.9 uptime)
 * - SLA (Service Level Agreement): Kontrat
 * - Error budget: SLO'nun izin verdiği hata payı
 * ============================================================================
 */
public class ObservabilityShowcase {

    // ========================================================================
    // 1. STRUCTURED LOGGING
    // ========================================================================
    static class StructuredLogger {
        enum Level { TRACE, DEBUG, INFO, WARN, ERROR }

        private final String serviceName;
        private final Map<String, String> mdc = new ConcurrentHashMap<>(); // MDC context

        StructuredLogger(String serviceName) {
            this.serviceName = serviceName;
        }

        void setMDC(String key, String value) { mdc.put(key, value); }
        void clearMDC() { mdc.clear(); }

        void log(Level level, String message, Map<String, Object> context) {
            Map<String, Object> logEntry = new LinkedHashMap<>();
            logEntry.put("timestamp", Instant.now().toString());
            logEntry.put("level", level.name());
            logEntry.put("service", serviceName);
            logEntry.put("message", message);

            // MDC bilgilerini ekle
            if (!mdc.isEmpty()) {
                logEntry.put("mdc", new HashMap<>(mdc));
            }

            // Ek context
            if (context != null && !context.isEmpty()) {
                logEntry.putAll(context);
            }

            // JSON formatında log (gerçekte SLF4J + Logback JSON kullanılır)
            System.out.println("  " + toJson(logEntry));
        }

        void info(String message) { log(Level.INFO, message, null); }
        void info(String message, Map<String, Object> ctx) { log(Level.INFO, message, ctx); }
        void warn(String message, Map<String, Object> ctx) { log(Level.WARN, message, ctx); }
        void error(String message, Throwable ex) {
            log(Level.ERROR, message, Map.of(
                "error_type", ex.getClass().getSimpleName(),
                "error_message", ex.getMessage() != null ? ex.getMessage() : "null"
            ));
        }

        private String toJson(Map<String, Object> map) {
            StringBuilder sb = new StringBuilder("{");
            int i = 0;
            for (var entry : map.entrySet()) {
                if (i > 0) sb.append(", ");
                sb.append("\"").append(entry.getKey()).append("\": ");
                if (entry.getValue() instanceof String) {
                    sb.append("\"").append(entry.getValue()).append("\"");
                } else {
                    sb.append(entry.getValue());
                }
                i++;
            }
            sb.append("}");
            return sb.toString();
        }
    }

    // ========================================================================
    // 2. METRICS
    // ========================================================================
    static class MetricsRegistry {
        private final Map<String, AtomicLong> counters = new ConcurrentHashMap<>();
        private final Map<String, AtomicLong> gauges = new ConcurrentHashMap<>();
        private final Map<String, List<Double>> histograms = new ConcurrentHashMap<>();

        // Counter: Sadece artar
        void incrementCounter(String name) {
            counters.computeIfAbsent(name, k -> new AtomicLong(0)).incrementAndGet();
        }

        void incrementCounter(String name, long amount) {
            counters.computeIfAbsent(name, k -> new AtomicLong(0)).addAndGet(amount);
        }

        // Gauge: Yükselir ve alçalır
        void setGauge(String name, long value) {
            gauges.computeIfAbsent(name, k -> new AtomicLong(0)).set(value);
        }

        // Histogram: Değer dağılımı
        void recordHistogram(String name, double value) {
            histograms.computeIfAbsent(name, k -> new CopyOnWriteArrayList<>()).add(value);
        }

        // Timer: Süre ölçümü
        <T> T timer(String name, java.util.function.Supplier<T> action) {
            long start = System.nanoTime();
            try {
                return action.get();
            } finally {
                double elapsed = (System.nanoTime() - start) / 1_000_000.0;
                recordHistogram(name + "_ms", elapsed);
            }
        }

        void printMetrics() {
            System.out.println("  === Metrics ===");
            counters.forEach((k, v) -> System.out.println("  [Counter] " + k + ": " + v.get()));
            gauges.forEach((k, v) -> System.out.println("  [Gauge] " + k + ": " + v.get()));
            histograms.forEach((name, values) -> {
                DoubleSummaryStatistics stats = values.stream().mapToDouble(d -> d).summaryStatistics();
                System.out.printf("  [Histogram] %s: count=%d, avg=%.2f, min=%.2f, max=%.2f%n",
                        name, stats.getCount(), stats.getAverage(), stats.getMin(), stats.getMax());
            });
        }
    }

    // ========================================================================
    // 3. DISTRIBUTED TRACING (Simplified)
    // ========================================================================
    static class TraceContext {
        private final String traceId;
        private final String spanId;
        private final String parentSpanId;
        private final String serviceName;
        private final String operationName;
        private final long startTime;
        private long endTime;
        private final Map<String, String> tags = new HashMap<>();
        private final List<TraceContext> childSpans = new ArrayList<>();

        TraceContext(String serviceName, String operationName) {
            this(UUID.randomUUID().toString().substring(0, 16), null, serviceName, operationName);
        }

        TraceContext(String traceId, String parentSpanId, String serviceName, String operationName) {
            this.traceId = traceId;
            this.spanId = UUID.randomUUID().toString().substring(0, 8);
            this.parentSpanId = parentSpanId;
            this.serviceName = serviceName;
            this.operationName = operationName;
            this.startTime = System.currentTimeMillis();
        }

        TraceContext createChildSpan(String service, String operation) {
            TraceContext child = new TraceContext(traceId, spanId, service, operation);
            childSpans.add(child);
            return child;
        }

        void addTag(String key, String value) { tags.put(key, value); }

        void finish() {
            endTime = System.currentTimeMillis();
        }

        void print(String indent) {
            long duration = endTime > 0 ? endTime - startTime : System.currentTimeMillis() - startTime;
            System.out.printf("%s[%s] %s/%s (trace=%s, span=%s, duration=%dms) %s%n",
                    indent, serviceName, operationName, tags, traceId, spanId, duration,
                    parentSpanId != null ? "parent=" + parentSpanId : "ROOT");
            childSpans.forEach(child -> child.print(indent + "  "));
        }
    }

    // ========================================================================
    // 4. HEALTH CHECK
    // ========================================================================
    static class HealthChecker {
        enum Status { UP, DOWN, DEGRADED }

        record HealthResult(Status status, Map<String, ComponentHealth> components) {}
        record ComponentHealth(Status status, String detail) {}

        private final Map<String, java.util.function.Supplier<ComponentHealth>> checks = new LinkedHashMap<>();

        void registerCheck(String name, java.util.function.Supplier<ComponentHealth> check) {
            checks.put(name, check);
        }

        HealthResult check() {
            Map<String, ComponentHealth> results = new LinkedHashMap<>();
            Status overallStatus = Status.UP;

            for (var entry : checks.entrySet()) {
                try {
                    ComponentHealth health = entry.getValue().get();
                    results.put(entry.getKey(), health);
                    if (health.status() == Status.DOWN) overallStatus = Status.DOWN;
                    else if (health.status() == Status.DEGRADED && overallStatus == Status.UP) {
                        overallStatus = Status.DEGRADED;
                    }
                } catch (Exception e) {
                    results.put(entry.getKey(), new ComponentHealth(Status.DOWN, e.getMessage()));
                    overallStatus = Status.DOWN;
                }
            }
            return new HealthResult(overallStatus, results);
        }
    }

    // ========================================================================
    // 5. ALERT RULES
    // ========================================================================
    static void alertingBestPractices() {
        System.out.println("""
              
              ALERTING BEST PRACTICES:
              
              ┌──────────────────────────────────────────────────────────────┐
              │ Severity │ Response Time │ Example                          │
              ├──────────────────────────────────────────────────────────────┤
              │ P1-CRIT  │ < 15 min      │ Service down, data loss         │
              │ P2-HIGH  │ < 1 hour      │ High error rate, degraded       │
              │ P3-MED   │ < 4 hours     │ Elevated latency, disk usage    │
              │ P4-LOW   │ Next business │ Warning thresholds, minor bugs  │
              └──────────────────────────────────────────────────────────────┘
              
              KEY METRICS TO ALERT ON (RED Method):
              - Rate    : Request rate (requests/sec)
              - Errors  : Error rate (errors/sec or error %)
              - Duration: Response time (p50, p95, p99)
              
              USE Method (for resources):
              - Utilization: CPU, Memory, Disk usage
              - Saturation : Queue depth, thread pool
              - Errors     : System errors, timeouts
              
              GOLDEN SIGNALS (Google SRE):
              1. Latency   → p99 response time > 500ms → ALERT
              2. Traffic    → Requests per second
              3. Errors     → Error rate > 1% → ALERT
              4. Saturation → CPU > 80% → WARNING, > 95% → CRITICAL
              
              ANTI-PATTERNS:
              ❌ Alert fatigue (çok fazla alarm)
              ❌ Metric olmadan alarm
              ❌ Runbook'suz alarm
              ❌ Sadece threshold-based (anomaly detection de kullan)
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) throws Exception {
        System.out.println("=== Observability Demo ===\n");

        // Structured Logging
        System.out.println("--- 1. Structured Logging ---");
        var logger = new StructuredLogger("order-service");
        logger.setMDC("requestId", "req-abc-123");
        logger.setMDC("userId", "user-42");
        logger.info("Processing order", Map.of("orderId", "ORD-001", "amount", 99.99));
        logger.warn("Slow query detected", Map.of("query", "findByStatus", "duration_ms", 1500));
        logger.error("Payment failed", new RuntimeException("Insufficient funds"));

        // Metrics
        System.out.println("\n--- 2. Metrics ---");
        var metrics = new MetricsRegistry();
        metrics.incrementCounter("http_requests_total");
        metrics.incrementCounter("http_requests_total");
        metrics.incrementCounter("http_requests_total");
        metrics.setGauge("active_connections", 42);
        metrics.recordHistogram("response_time_ms", 15.5);
        metrics.recordHistogram("response_time_ms", 22.3);
        metrics.recordHistogram("response_time_ms", 8.1);
        metrics.timer("db_query_ms", () -> {
            try { Thread.sleep(10); } catch (Exception e) {}
            return "result";
        });
        metrics.printMetrics();

        // Distributed Tracing
        System.out.println("\n--- 3. Distributed Tracing ---");
        var rootSpan = new TraceContext("api-gateway", "POST /orders");
        rootSpan.addTag("http.method", "POST");

        var orderSpan = rootSpan.createChildSpan("order-service", "createOrder");
        var dbSpan = orderSpan.createChildSpan("order-service", "db.insert");
        dbSpan.addTag("db.type", "postgresql");
        Thread.sleep(10);
        dbSpan.finish();

        var paymentSpan = orderSpan.createChildSpan("payment-service", "processPayment");
        Thread.sleep(15);
        paymentSpan.finish();
        orderSpan.finish();

        rootSpan.finish();
        rootSpan.print("  ");

        // Health Check
        System.out.println("\n--- 4. Health Check ---");
        var healthChecker = new HealthChecker();
        healthChecker.registerCheck("database", () ->
                new HealthChecker.ComponentHealth(HealthChecker.Status.UP, "Connected to PostgreSQL"));
        healthChecker.registerCheck("redis", () ->
                new HealthChecker.ComponentHealth(HealthChecker.Status.UP, "Redis responding"));
        healthChecker.registerCheck("kafka", () ->
                new HealthChecker.ComponentHealth(HealthChecker.Status.DEGRADED, "High consumer lag"));

        var health = healthChecker.check();
        System.out.println("  Overall: " + health.status());
        health.components().forEach((name, comp) ->
                System.out.println("  " + name + ": " + comp.status() + " - " + comp.detail()));

        alertingBestPractices();
    }
}

