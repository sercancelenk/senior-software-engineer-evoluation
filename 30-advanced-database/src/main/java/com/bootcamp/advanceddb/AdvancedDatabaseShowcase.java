package com.bootcamp.advanceddb;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

/**
 * ============================================================================
 * ADVANCED DATABASE & DATA MODELING - Senior Developer Bootcamp
 * ============================================================================
 *
 * İÇİNDEKİLER:
 * 1. Database Scaling Patterns (Sharding, Partitioning, Replication)
 * 2. Index Deep Dive (B-Tree, Hash, GIN, GiST)
 * 3. Query Optimization & EXPLAIN ANALYZE
 * 4. Connection Pooling (HikariCP)
 * 5. NoSQL Patterns (Document, Key-Value, Column, Graph)
 * 6. Data Modeling Patterns
 * 7. Database Migration Strategies
 * 8. Multi-Tenancy Patterns
 * ============================================================================
 */
public class AdvancedDatabaseShowcase {

    // ========================================================================
    // 1. DATABASE SCALING PATTERNS
    // ========================================================================
    static void scalingPatterns() {
        System.out.println("=== 1. Database Scaling Patterns ===\n");

        System.out.println("""
              VERTICAL SCALING (Scale Up):
              → Daha güçlü sunucu (CPU, RAM, SSD)
              → Basit ama limit var
              
              HORIZONTAL SCALING (Scale Out):
              
              1. REPLICATION:
              ┌──────────┐     ┌──────────────┐
              │  Primary  │ ──→ │ Replica 1    │ ← Read
              │  (Write)  │ ──→ │ Replica 2    │ ← Read
              │           │ ──→ │ Replica 3    │ ← Read
              └──────────┘     └──────────────┘
              
              → Sync Replication: Güçlü consistency, yüksek latency
              → Async Replication: Düşük latency, eventual consistency
              → Semi-sync: En az 1 replica onay sonrası commit
              
              2. PARTITIONING (Table-level):
              ┌───────────────────────────────────────────────┐
              │ orders table                                   │
              │ ┌───────────────┐ ┌───────────────┐           │
              │ │ 2024_Q1       │ │ 2024_Q2       │ ...       │
              │ │ Jan-Mar data  │ │ Apr-Jun data  │           │
              │ └───────────────┘ └───────────────┘           │
              └───────────────────────────────────────────────┘
              
              → Range Partitioning: Tarih aralığı, ID aralığı
              → List Partitioning:  Ülke, kategori
              → Hash Partitioning:  Hash(user_id) % N
              
              3. SHARDING (Database-level):
              ┌──────────┐     ┌──────────────┐
              │ App      │ ──→ │ Shard 1      │  users A-M
              │ (Router) │ ──→ │ Shard 2      │  users N-Z
              └──────────┘     └──────────────┘
              
              Shard Key SEÇİMİ KRİTİK:
              ✅ Yüksek kardinalite (user_id iyi, country kötü)
              ✅ Dengeli dağılım (hotspot olmamalı)
              ✅ Sorgu pattern'ine uygun (shard-local queries)
              ❌ Cross-shard join → kaçının!
              """);
    }

    // ========================================================================
    // 2. INDEX DEEP DIVE
    // ========================================================================
    static void indexDeepDive() {
        System.out.println("=== 2. Index Deep Dive ===\n");

        System.out.println("""
              INDEX TÜRLERİ:
              ┌──────────────┬────────────────────────────────────────────┐
              │ B-Tree       │ Default. Range queries, equality, sorting │
              │              │ WHERE age > 25 AND age < 50               │
              ├──────────────┼────────────────────────────────────────────┤
              │ Hash         │ Sadece equality. WHERE id = 123           │
              │              │ Range query DESTEKLEMez!                  │
              ├──────────────┼────────────────────────────────────────────┤
              │ GIN          │ Full-text search, JSONB, arrays           │
              │              │ WHERE tags @> '{java}'                    │
              ├──────────────┼────────────────────────────────────────────┤
              │ GiST         │ Geometric data, range types               │
              │              │ PostGIS, nearest neighbor                 │
              ├──────────────┼────────────────────────────────────────────┤
              │ BRIN         │ Doğal sıralı büyük tablolar (timestamp)   │
              │              │ Çok küçük boyut, IoT/log tabloları        │
              └──────────────┴────────────────────────────────────────────┘
              
              COMPOSITE INDEX SIRASI:
              CREATE INDEX idx ON orders(status, created_at, customer_id);
              
              → Leftmost prefix kuralı:
              ✅ WHERE status = 'ACTIVE'
              ✅ WHERE status = 'ACTIVE' AND created_at > '2024-01-01'
              ✅ WHERE status = 'ACTIVE' AND created_at > '2024-01-01' AND customer_id = 5
              ❌ WHERE created_at > '2024-01-01'  (status atlandi!)
              ❌ WHERE customer_id = 5              (ilk 2 atlandı!)
              
              COVERING INDEX (Index-Only Scan):
              CREATE INDEX idx ON orders(status) INCLUDE (total, customer_id);
              → Heap page'e gitmeye gerek yok, index'ten direkt oku
              
              PARTIAL INDEX:
              CREATE INDEX idx ON orders(created_at)
              WHERE status = 'ACTIVE';
              → Sadece aktif siparişler için index (daha küçük, daha hızlı)
              
              INDEX ANTİ-PATTERNLERİ:
              ❌ Her kolona index → write performansı düşer
              ❌ Low cardinality index (boolean) → seq scan daha hızlı
              ❌ Unused index → gereksiz disk & write overhead
              ❌ Over-indexing → maintenance cost
              """);
    }

    // ========================================================================
    // 3. QUERY OPTIMIZATION
    // ========================================================================
    static void queryOptimization() {
        System.out.println("=== 3. Query Optimization ===\n");

        System.out.println("""
              EXPLAIN ANALYZE OKUMA:
              
              EXPLAIN (ANALYZE, BUFFERS, FORMAT TEXT)
              SELECT * FROM orders WHERE customer_id = 123;
              
              ┌─────────────────────────────────────────────────────────────┐
              │ Index Scan using idx_customer_id on orders                  │
              │   Index Cond: (customer_id = 123)                          │
              │   Rows Removed by Filter: 0                                │
              │   Buffers: shared hit=5                                    │
              │   Planning Time: 0.1ms                                     │
              │   Execution Time: 0.05ms                                   │
              └─────────────────────────────────────────────────────────────┘
              
              SCAN TÜRLERİ (hızdan yavaşa):
              1. Index Only Scan  → En hızlı, sadece index okuyor
              2. Index Scan       → Index + heap page
              3. Bitmap Index Scan→ Birden fazla index birleştirme
              4. Sequential Scan  → Tüm tabloyu tarama (büyük tablolarda kötü!)
              
              N+1 QUERY PROBLEMİ:
              ❌ 
              List<Order> orders = orderRepo.findAll();  // 1 query
              for (Order o : orders) {
                  o.getCustomer().getName();  // N queries (lazy loading!)
              }
              
              ✅ ÇÖZÜMLER:
              @EntityGraph(attributePaths = {"customer"})
              @Query("SELECT o FROM Order o JOIN FETCH o.customer")
              → Tek query ile tüm veriyi çek
              
              PAGINATION:
              ❌ OFFSET/LIMIT → Büyük offset'lerde yavaş (OFFSET 1000000)
              ✅ Keyset/Cursor pagination:
                 WHERE id > :lastId ORDER BY id LIMIT 20
              → Sabit performans, offset bağımsız
              
              BATCH OPERATIONS:
              ❌ Tek tek INSERT (N roundtrip)
              ✅ Batch INSERT:
                 INSERT INTO orders VALUES (...), (...), (...);
                 spring.jpa.properties.hibernate.jdbc.batch_size=50
              """);
    }

    // ========================================================================
    // 4. CONNECTION POOLING
    // ========================================================================
    static void connectionPooling() {
        System.out.println("=== 4. Connection Pooling ===\n");

        System.out.println("""
              HikariCP (Spring Boot default):
              
              spring:
                datasource:
                  hikari:
                    maximum-pool-size: 10        # CPU core * 2 + disk spindle
                    minimum-idle: 5               # Boşta bekleyen min connection
                    connection-timeout: 30000     # Bağlantı bekleme süresi (ms)
                    idle-timeout: 600000          # Boş connection max yaşam süresi
                    max-lifetime: 1800000         # Connection max yaşam süresi
                    leak-detection-threshold: 60000  # Leak tespiti
              
              POOL SIZE FORMÜLÜ (PostgreSQL):
              connections = (core_count * 2) + effective_spindle_count
              
              Örnek: 4 CPU, SSD → (4 * 2) + 1 = 9 connections
              
              ⚠️ YAYGININ HATA: Pool size çok büyük yapmak
              → Daha fazla connection ≠ daha iyi performans
              → Context switching overhead artar
              → Database max_connections limitine dikkat
              
              MONITORING:
              ┌────────────────────┬──────────────────────────────────┐
              │ Metrik             │ İzlenecek                        │
              ├────────────────────┼──────────────────────────────────┤
              │ Active connections │ Pool size'a yakınsa → artır      │
              │ Pending requests   │ > 0 ise → pool yetersiz         │
              │ Connection wait    │ > connection-timeout → sorun!    │
              │ Leaked connections │ > 0 ise → connection leak var!   │
              └────────────────────┴──────────────────────────────────┘
              """);
    }

    // ========================================================================
    // 5. NoSQL PATTERNS
    // ========================================================================
    static void nosqlPatterns() {
        System.out.println("=== 5. NoSQL Data Model Patterns ===\n");

        System.out.println("""
              NoSQL DB TÜRLERİ:
              ┌────────────────┬──────────────────┬───────────────────────────┐
              │ Tür            │ Örnekler         │ Kullanım                  │
              ├────────────────┼──────────────────┼───────────────────────────┤
              │ Document       │ MongoDB,         │ Flexible schema,          │
              │                │ Couchbase        │ nested data               │
              ├────────────────┼──────────────────┼───────────────────────────┤
              │ Key-Value      │ Redis,           │ Cache, session,           │
              │                │ DynamoDB         │ simple lookups            │
              ├────────────────┼──────────────────┼───────────────────────────┤
              │ Wide Column    │ Cassandra,       │ Time-series, IoT,         │
              │                │ HBase            │ write-heavy workloads     │
              ├────────────────┼──────────────────┼───────────────────────────┤
              │ Graph          │ Neo4j,           │ Social networks,          │
              │                │ Amazon Neptune   │ recommendations           │
              ├────────────────┼──────────────────┼───────────────────────────┤
              │ Time-Series    │ InfluxDB,        │ Metrics, monitoring,      │
              │                │ TimescaleDB      │ IoT sensor data           │
              ├────────────────┼──────────────────┼───────────────────────────┤
              │ Search Engine  │ Elasticsearch,   │ Full-text search,         │
              │                │ OpenSearch       │ log analytics             │
              └────────────────┴──────────────────┴───────────────────────────┘
              
              MongoDB DATA MODELING:
              
              EMBEDDING (Denormalization):
              {
                  "orderId": "ORD-001",
                  "customer": {                    ← Embedded
                      "name": "Ali",
                      "email": "ali@mail.com"
                  },
                  "items": [                       ← Embedded array
                      {"product": "Laptop", "qty": 1}
                  ]
              }
              ✅ Tek query ile tüm veri
              ❌ Veri tekrarı, güncelleme zorluğu
              
              REFERENCING (Normalization):
              {
                  "orderId": "ORD-001",
                  "customerId": "CUST-001",        ← Reference
                  "itemIds": ["ITEM-001"]           ← Reference
              }
              ✅ Veri tekrarı yok
              ❌ Join/lookup gerekli (performans)
              
              KURAL: "Data that is accessed together should be stored together"
              """);
    }

    // ========================================================================
    // 6. MULTI-TENANCY PATTERNS
    // ========================================================================
    static void multiTenancy() {
        System.out.println("=== 6. Multi-Tenancy Patterns ===\n");

        System.out.println("""
              MULTI-TENANCY STRATEJİLERİ:
              
              1. DATABASE PER TENANT:
              ┌──────────┐  ┌──────────┐  ┌──────────┐
              │ Tenant A │  │ Tenant B │  │ Tenant C │
              │   DB     │  │   DB     │  │   DB     │
              └──────────┘  └──────────┘  └──────────┘
              ✅ Tam izolasyon, güvenlik, performans
              ❌ Yüksek maliyet, migration karmaşıklığı
              
              2. SCHEMA PER TENANT:
              ┌─────────────────────────────┐
              │ Single Database              │
              │ ┌─────────┐ ┌─────────┐     │
              │ │Schema A │ │Schema B │ ... │
              │ └─────────┘ └─────────┘     │
              └─────────────────────────────┘
              ✅ İyi izolasyon, orta maliyet
              ❌ Schema migration per tenant
              
              3. SHARED TABLE (Row-Level):
              ┌─────────────────────────────────────┐
              │ orders table                         │
              │ tenant_id │ order_id │ data          │
              │ A         │ 001     │ ...           │
              │ B         │ 002     │ ...           │
              │ A         │ 003     │ ...           │
              └─────────────────────────────────────┘
              ✅ Düşük maliyet, basit deployment
              ❌ Tenant izolasyonu zayıf, noisy neighbor
              
              → Row Level Security (RLS) ile güvenlik:
              CREATE POLICY tenant_isolation ON orders
              USING (tenant_id = current_setting('app.tenant_id'));
              """);
    }

    // ========================================================================
    // 7. SHARDING SIMULATION
    // ========================================================================

    static class ShardRouter {
        private final int shardCount;
        private final Map<Integer, List<String>> shards = new HashMap<>();

        ShardRouter(int shardCount) {
            this.shardCount = shardCount;
            for (int i = 0; i < shardCount; i++) {
                shards.put(i, new ArrayList<>());
            }
        }

        int getShardId(String key) {
            return Math.abs(key.hashCode()) % shardCount;
        }

        void insert(String key, String value) {
            int shardId = getShardId(key);
            shards.get(shardId).add(key + "=" + value);
        }

        Map<Integer, List<String>> getShards() { return shards; }
    }

    static void shardingDemo() {
        System.out.println("=== 7. Sharding Simulation ===\n");

        ShardRouter router = new ShardRouter(3);

        // Insert data - otomatik shard'a yönlendirilir
        String[] users = {"alice", "bob", "charlie", "diana", "eve", "frank",
                "grace", "hank", "ivy", "jack", "kate", "leo"};

        for (String user : users) {
            router.insert(user, "data_for_" + user);
        }

        // Shard dağılımını göster
        System.out.println("  Shard Distribution (" + router.shardCount + " shards):");
        router.getShards().forEach((shardId, data) -> {
            System.out.printf("  ├── Shard %d: %d records → %s%n",
                    shardId, data.size(), data.stream().map(d -> d.split("=")[0]).toList());
        });

        // Query routing
        String queryUser = "alice";
        System.out.println("\n  Query: WHERE user='" + queryUser + "'");
        System.out.println("  → Routed to Shard " + router.getShardId(queryUser));
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   ADVANCED DATABASE & DATA MODELING                 ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        scalingPatterns();
        indexDeepDive();
        queryOptimization();
        connectionPooling();
        nosqlPatterns();
        multiTenancy();
        shardingDemo();
    }
}

