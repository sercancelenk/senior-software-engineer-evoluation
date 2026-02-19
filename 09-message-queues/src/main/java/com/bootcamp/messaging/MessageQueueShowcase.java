package com.bootcamp.messaging;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * ============================================================================
 * MESSAGE QUEUES - Senior Developer Bootcamp
 * ============================================================================
 *
 * Asenkron iletişim ve event-driven mimari için mesaj kuyrukları:
 *
 * 1. TEMEL KAVRAMLAR
 *    - Producer / Consumer
 *    - Topic / Queue
 *    - Publish-Subscribe vs Point-to-Point
 *    - Message ordering, idempotency, exactly-once delivery
 *
 * 2. KAFKA vs RabbitMQ
 *    ┌──────────────────┬──────────────────┬──────────────────────┐
 *    │                  │ Apache Kafka     │ RabbitMQ             │
 *    ├──────────────────┼──────────────────┼──────────────────────┤
 *    │ Model            │ Log-based        │ Message broker       │
 *    │ Ordering         │ Per partition    │ Per queue            │
 *    │ Retention        │ Time-based       │ Acknowledged=deleted │
 *    │ Throughput       │ Very high        │ Moderate             │
 *    │ Replay           │ ✅ Yes           │ ❌ No               │
 *    │ Routing          │ Topic-partition  │ Exchange-binding     │
 *    │ Use Case         │ Event streaming  │ Task queue, RPC      │
 *    │ Protocols        │ Custom TCP       │ AMQP, MQTT, STOMP   │
 *    └──────────────────┴──────────────────┴──────────────────────┘
 *
 * 3. PATTERNS
 *    - Saga Pattern (distributed transactions)
 *    - Outbox Pattern (reliable publishing)
 *    - Dead Letter Queue (failed messages)
 *    - Retry with Backoff
 *    - Competing Consumers
 *    - Event Sourcing
 * ============================================================================
 */
public class MessageQueueShowcase {

    // ========================================================================
    // IN-MEMORY MESSAGE BROKER SIMULATION
    // ========================================================================
    // Kafka/RabbitMQ konseptlerini anlamak için basitleştirilmiş implementasyon

    // Message record
    record Message(String id, String topic, String key, String payload, long timestamp) {
        Message(String topic, String key, String payload) {
            this(UUID.randomUUID().toString(), topic, key, payload, System.currentTimeMillis());
        }
    }

    // Topic with partitions (Kafka benzeri)
    static class Topic {
        private final String name;
        private final int partitionCount;
        private final List<List<Message>> partitions;

        Topic(String name, int partitionCount) {
            this.name = name;
            this.partitionCount = partitionCount;
            this.partitions = new ArrayList<>();
            for (int i = 0; i < partitionCount; i++) {
                partitions.add(new CopyOnWriteArrayList<>());
            }
        }

        // Key-based partitioning (Kafka gibi)
        int getPartition(String key) {
            return Math.abs(key.hashCode()) % partitionCount;
        }

        void publish(Message message) {
            int partition = getPartition(message.key());
            partitions.get(partition).add(message);
        }

        List<Message> getMessages(int partition, int offset) {
            List<Message> partitionMessages = partitions.get(partition);
            if (offset >= partitionMessages.size()) return Collections.emptyList();
            return partitionMessages.subList(offset, partitionMessages.size());
        }
    }

    // Simple Message Broker
    static class MessageBroker {
        private final Map<String, Topic> topics = new ConcurrentHashMap<>();
        private final Map<String, List<Consumer<Message>>> subscribers = new ConcurrentHashMap<>();

        Topic createTopic(String name, int partitions) {
            Topic topic = new Topic(name, partitions);
            topics.put(name, topic);
            return topic;
        }

        void publish(String topicName, String key, String payload) {
            Topic topic = topics.get(topicName);
            if (topic == null) throw new IllegalArgumentException("Topic not found: " + topicName);

            Message message = new Message(topicName, key, payload);
            topic.publish(message);

            // Notify subscribers
            subscribers.getOrDefault(topicName, Collections.emptyList())
                    .forEach(handler -> handler.accept(message));

            System.out.println("  [Broker] Published to " + topicName + "[" +
                    topic.getPartition(key) + "]: key=" + key);
        }

        void subscribe(String topicName, Consumer<Message> handler) {
            subscribers.computeIfAbsent(topicName, k -> new CopyOnWriteArrayList<>()).add(handler);
        }
    }

    // ========================================================================
    // OUTBOX PATTERN
    // ========================================================================
    // Veritabanı ve mesaj kuyruğu arasında tutarlılık sağlamak için.
    // Transaction ile outbox tablosuna yaz, ayrı bir process ile kuyruğa gönder.

    static class OutboxEntry {
        final String id = UUID.randomUUID().toString();
        final String aggregateType;
        final String aggregateId;
        final String eventType;
        final String payload;
        boolean published = false;

        OutboxEntry(String aggregateType, String aggregateId, String eventType, String payload) {
            this.aggregateType = aggregateType;
            this.aggregateId = aggregateId;
            this.eventType = eventType;
            this.payload = payload;
        }
    }

    static class OutboxProcessor {
        private final List<OutboxEntry> outbox = new CopyOnWriteArrayList<>();
        private final MessageBroker broker;

        OutboxProcessor(MessageBroker broker) {
            this.broker = broker;
        }

        // Bu method transactional olmalı (DB transaction içinde)
        void saveWithOutbox(String aggregateType, String aggregateId,
                           String eventType, String payload) {
            // 1. Entity'yi kaydet (simulate)
            System.out.println("  [Outbox] Saving entity: " + aggregateType + "/" + aggregateId);

            // 2. Aynı transaction'da outbox'a yaz
            OutboxEntry entry = new OutboxEntry(aggregateType, aggregateId, eventType, payload);
            outbox.add(entry);
            System.out.println("  [Outbox] Entry added: " + eventType);
        }

        // Ayrı bir scheduled job ile çalışır
        void processOutbox() {
            outbox.stream()
                    .filter(e -> !e.published)
                    .forEach(entry -> {
                        try {
                            broker.publish(entry.aggregateType + ".events",
                                    entry.aggregateId, entry.payload);
                            entry.published = true;
                            System.out.println("  [Outbox] Published: " + entry.eventType);
                        } catch (Exception e) {
                            System.out.println("  [Outbox] Failed to publish, will retry: " + e.getMessage());
                        }
                    });
        }
    }

    // ========================================================================
    // DEAD LETTER QUEUE (DLQ)
    // ========================================================================
    static class DeadLetterQueue {
        private final Queue<FailedMessage> dlq = new ConcurrentLinkedQueue<>();

        record FailedMessage(Message original, String errorReason, int retryCount, long failedAt) {}

        void addToDLQ(Message message, String reason, int retryCount) {
            dlq.offer(new FailedMessage(message, reason, retryCount, System.currentTimeMillis()));
            System.out.println("  [DLQ] Message sent to DLQ: " + message.key() + " - " + reason);
        }

        // Retry with exponential backoff
        void retryFromDLQ(Consumer<Message> handler) {
            FailedMessage failed = dlq.poll();
            if (failed != null) {
                long backoff = (long) Math.pow(2, failed.retryCount()) * 1000;
                System.out.println("  [DLQ] Retrying after " + backoff + "ms: " + failed.original().key());
                handler.accept(failed.original());
            }
        }

        int size() { return dlq.size(); }
    }

    // ========================================================================
    // IDEMPOTENT CONSUMER
    // ========================================================================
    // Aynı mesajı birden fazla kez işlense bile aynı sonucu garanti eder.

    static class IdempotentConsumer {
        private final Set<String> processedIds = ConcurrentHashMap.newKeySet();
        private final Consumer<Message> handler;

        IdempotentConsumer(Consumer<Message> handler) {
            this.handler = handler;
        }

        void consume(Message message) {
            if (processedIds.contains(message.id())) {
                System.out.println("  [Idempotent] Duplicate detected, skipping: " + message.id());
                return;
            }
            handler.accept(message);
            processedIds.add(message.id());
        }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Message Queue Demo ===\n");

        // Broker setup
        System.out.println("--- 1. Basic Pub-Sub ---");
        MessageBroker broker = new MessageBroker();
        broker.createTopic("orders", 3);
        broker.createTopic("order.events", 3);

        // Subscribe
        broker.subscribe("orders", msg ->
                System.out.println("  [Consumer-1] Received: " + msg.payload()));
        broker.subscribe("orders", msg ->
                System.out.println("  [Consumer-2] Received: " + msg.payload()));

        // Publish
        broker.publish("orders", "user-1", "{\"orderId\":\"ORD-001\",\"amount\":99.99}");
        broker.publish("orders", "user-2", "{\"orderId\":\"ORD-002\",\"amount\":149.99}");
        broker.publish("orders", "user-1", "{\"orderId\":\"ORD-003\",\"amount\":29.99}");

        // Outbox Pattern
        System.out.println("\n--- 2. Outbox Pattern ---");
        OutboxProcessor outbox = new OutboxProcessor(broker);
        broker.subscribe("order.events", msg ->
                System.out.println("  [Event Handler] " + msg.payload()));

        outbox.saveWithOutbox("order", "ORD-001", "OrderCreated",
                "{\"orderId\":\"ORD-001\",\"status\":\"CREATED\"}");
        outbox.processOutbox();

        // Dead Letter Queue
        System.out.println("\n--- 3. Dead Letter Queue ---");
        DeadLetterQueue dlq = new DeadLetterQueue();
        Message failedMsg = new Message("orders", "user-1", "bad payload");
        dlq.addToDLQ(failedMsg, "Deserialization error", 1);
        dlq.retryFromDLQ(msg -> System.out.println("  [Retry] Processing: " + msg.payload()));

        // Idempotent Consumer
        System.out.println("\n--- 4. Idempotent Consumer ---");
        IdempotentConsumer idempotent = new IdempotentConsumer(msg ->
                System.out.println("  [Process] " + msg.payload()));
        Message msg = new Message("orders", "user-1", "important order");
        idempotent.consume(msg);
        idempotent.consume(msg); // Duplicate - skipped!

        // Kafka Best Practices
        System.out.println("\n--- Kafka Best Practices ---");
        System.out.println("""
                1. Partition key seçimi: İlişkili mesajlar aynı partition'da
                   (örn: user-id key olarak → aynı kullanıcının siparişleri sıralı)
                2. Consumer group: Paralel tüketim, her partition tek consumer
                3. Idempotent producer: enable.idempotence=true
                4. Acks: acks=all (en güvenli, en yavaş)
                5. Retention: log.retention.hours=168 (7 gün)
                6. Replication: min.insync.replicas=2
                7. Batch size: batch.size=16384 (throughput vs latency)
                8. Schema Registry: Avro/Protobuf schema evolution
                9. Exactly-once: transactional.id + isolation.level=read_committed
                10. Monitoring: Consumer lag, throughput, error rate
                """);
    }
}

