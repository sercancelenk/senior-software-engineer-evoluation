package com.bootcamp.database;

/**
 * ============================================================================
 * DATABASE PRATİKLERİ - Senior Developer Bootcamp
 * ============================================================================
 *
 * 1. SQL vs NoSQL SEÇİM REHBERİ
 * ===============================
 *
 * ┌──────────────────┬──────────────────────┬──────────────────────┐
 * │                  │ SQL (RDBMS)          │ NoSQL                │
 * ├──────────────────┼──────────────────────┼──────────────────────┤
 * │ Veri Modeli      │ Tablolar, satırlar   │ Document, KV, Graph  │
 * │ Şema             │ Katı şema            │ Esnek şema           │
 * │ İlişkiler        │ JOIN ile             │ Denormalize / embed  │
 * │ Consistency      │ ACID                 │ BASE (eventually)    │
 * │ Ölçekleme        │ Vertical (genelde)   │ Horizontal           │
 * │ Örnek            │ PostgreSQL, MySQL    │ MongoDB, Cassandra   │
 * └──────────────────┴──────────────────────┴──────────────────────┘
 *
 * SQL Kullan:
 * - Karmaşık sorgular ve JOIN'ler gerektiğinde
 * - ACID garantisi kritik olduğunda (finans, e-ticaret)
 * - Veri ilişkileri karmaşık olduğunda
 *
 * NoSQL Kullan:
 * - Büyük veri, yüksek throughput gerektiğinde
 * - Esnek şema avantajlı olduğunda
 * - Horizontal scaling kritik olduğunda
 *
 * 2. INDEXING STRATEJİLERİ
 * ========================
 *
 * -- B-Tree Index (Default)
 * CREATE INDEX idx_users_email ON users(email);
 *
 * -- Composite Index (Multi-column) - Sıralama önemli!
 * CREATE INDEX idx_orders_user_date ON orders(user_id, created_at);
 *
 * -- Covering Index (tüm sorgu kolonlarını kapsar)
 * CREATE INDEX idx_orders_covering ON orders(user_id, status, total);
 *
 * -- Partial Index (sadece belirli koşuldaki satırlar)
 * CREATE INDEX idx_active_users ON users(email) WHERE status = 'ACTIVE';
 *
 * -- GIN Index (Full-text search, JSONB)
 * CREATE INDEX idx_products_tags ON products USING GIN(tags);
 *
 * ⚠️ Index Anti-patterns:
 * - Her kolona index KOYMA → yazma performansını düşürür
 * - Selectivity düşük kolonlara index (boolean gibi) faydasız
 * - Unused index'leri temizle
 * - EXPLAIN ANALYZE ile query plan kontrol et
 *
 * 3. QUERY OPTIMIZATION
 * =====================
 *
 * -- ❌ N+1 Problem
 * SELECT * FROM orders WHERE user_id = 1;
 * -- Her order için ayrı query:
 * SELECT * FROM order_items WHERE order_id = ?; -- N kez!
 *
 * -- ✅ JOIN ile tek sorguda
 * SELECT o.*, oi.*
 * FROM orders o
 * JOIN order_items oi ON o.id = oi.order_id
 * WHERE o.user_id = 1;
 *
 * -- ✅ Batch loading (JPA @BatchSize)
 * -- ✅ Fetch Join (JPQL: JOIN FETCH)
 *
 * -- Pagination best practices:
 * -- ❌ OFFSET-based (büyük offset'lerde yavaş)
 * SELECT * FROM products ORDER BY id LIMIT 20 OFFSET 10000;
 *
 * -- ✅ Keyset (Cursor) pagination (performanslı)
 * SELECT * FROM products WHERE id > :lastId ORDER BY id LIMIT 20;
 *
 * 4. TRANSACTION ISOLATION LEVELS
 * ================================
 *
 * ┌───────────────────┬────────────┬──────────────┬────────────┐
 * │ Level             │ Dirty Read │ Non-Repeat   │ Phantom    │
 * ├───────────────────┼────────────┼──────────────┼────────────┤
 * │ READ_UNCOMMITTED  │ ✅ Olabilir│ ✅ Olabilir  │ ✅ Olabilir│
 * │ READ_COMMITTED    │ ❌ Olmaz   │ ✅ Olabilir  │ ✅ Olabilir│
 * │ REPEATABLE_READ   │ ❌ Olmaz   │ ❌ Olmaz     │ ✅ Olabilir│
 * │ SERIALIZABLE      │ ❌ Olmaz   │ ❌ Olmaz     │ ❌ Olmaz   │
 * └───────────────────┴────────────┴──────────────┴────────────┘
 *
 * PostgreSQL default: READ_COMMITTED
 * MySQL InnoDB default: REPEATABLE_READ
 *
 * 5. DATABASE MIGRATION (Flyway / Liquibase)
 * ==========================================
 *
 * -- V1__create_users.sql
 * CREATE TABLE users (
 *     id BIGSERIAL PRIMARY KEY,
 *     email VARCHAR(255) NOT NULL UNIQUE,
 *     name VARCHAR(100) NOT NULL,
 *     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
 * );
 *
 * -- V2__add_users_index.sql
 * CREATE INDEX idx_users_email ON users(email);
 *
 * -- V3__add_soft_delete.sql
 * ALTER TABLE users ADD COLUMN deleted_at TIMESTAMP;
 * ALTER TABLE users ADD COLUMN is_deleted BOOLEAN DEFAULT FALSE;
 *
 * Best Practices:
 * - Migration dosyaları asla değiştirilmez!
 * - Backward compatible migration'lar yaz
 * - Büyük migration'ları küçük adımlara böl
 * - Online schema migration araçları kullan (büyük tablolar için)
 *
 * 6. CONNECTION POOLING
 * =====================
 *
 * HikariCP Konfigürasyonu:
 * spring.datasource.hikari.maximum-pool-size=10
 * spring.datasource.hikari.minimum-idle=5
 * spring.datasource.hikari.idle-timeout=300000
 * spring.datasource.hikari.max-lifetime=1800000
 * spring.datasource.hikari.connection-timeout=30000
 *
 * Formula: pool_size = (core_count * 2) + effective_spindle_count
 * Genelde 10-20 arası yeterli (çoğu uygulama için)
 *
 * 7. SHARDING STRATEJİLERİ
 * =========================
 *
 * Range-based: user_id 1-1M → Shard 1, 1M-2M → Shard 2
 * Hash-based: shard = hash(user_id) % shard_count
 * Geography: Europe → Shard-EU, US → Shard-US
 * Tenant-based: Her tenant kendi shard'ında
 *
 * ============================================================================
 */
public class DatabasePracticesShowcase {

    // ========================================================================
    // REPOSITORY PATTERN (Clean Architecture)
    // ========================================================================

    // Domain Entity
    record User(Long id, String email, String name, boolean active) {}

    // Repository Interface (Domain layer'da)
    interface UserRepository {
        User findById(Long id);
        java.util.List<User> findByEmail(String email);
        User save(User user);
        void delete(Long id);
        java.util.List<User> findAllActive(int page, int size);
    }

    // Specification Pattern for complex queries
    @FunctionalInterface
    interface Specification<T> {
        boolean isSatisfiedBy(T entity);

        default Specification<T> and(Specification<T> other) {
            return entity -> this.isSatisfiedBy(entity) && other.isSatisfiedBy(entity);
        }

        default Specification<T> or(Specification<T> other) {
            return entity -> this.isSatisfiedBy(entity) || other.isSatisfiedBy(entity);
        }

        default Specification<T> not() {
            return entity -> !this.isSatisfiedBy(entity);
        }
    }

    // User specifications
    static class UserSpecifications {
        static Specification<User> isActive() {
            return User::active;
        }

        static Specification<User> emailContains(String domain) {
            return user -> user.email().contains(domain);
        }

        static Specification<User> nameStartsWith(String prefix) {
            return user -> user.name().startsWith(prefix);
        }
    }

    // ========================================================================
    // SOFT DELETE PATTERN
    // ========================================================================
    // Veriyi fiziksel olarak silmek yerine işaretle.
    // Audit trail, veri kurtarma, legal requirements için.

    record SoftDeletableEntity(Long id, String data, boolean deleted, java.time.LocalDateTime deletedAt) {
        SoftDeletableEntity markDeleted() {
            return new SoftDeletableEntity(id, data, true, java.time.LocalDateTime.now());
        }

        SoftDeletableEntity restore() {
            return new SoftDeletableEntity(id, data, false, null);
        }
    }

    // ========================================================================
    // OPTIMISTIC LOCKING
    // ========================================================================
    // Concurrent update'lerde veri tutarlılığı.
    // @Version annotation ile JPA'da otomatik.

    static class OptimisticLockingExample {
        record Product(Long id, String name, double price, int version) {
            Product updatePrice(double newPrice) {
                return new Product(id, name, newPrice, version + 1);
            }
        }

        // Simulate optimistic lock check
        static Product update(Product current, Product toUpdate) {
            if (current.version() != toUpdate.version()) {
                throw new RuntimeException(
                    "OptimisticLockException: Version mismatch. " +
                    "Current: " + current.version() + ", Expected: " + toUpdate.version());
            }
            return toUpdate.updatePrice(toUpdate.price());
        }
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Database Practices Demo ===\n");

        // Specification Pattern
        System.out.println("--- 1. Specification Pattern ---");
        var users = java.util.List.of(
            new User(1L, "alice@gmail.com", "Alice", true),
            new User(2L, "bob@company.com", "Bob", false),
            new User(3L, "charlie@gmail.com", "Charlie", true),
            new User(4L, "diana@company.com", "Diana", true)
        );

        var spec = UserSpecifications.isActive()
                .and(UserSpecifications.emailContains("gmail"));

        var filtered = users.stream().filter(spec::isSatisfiedBy).toList();
        System.out.println("  Active Gmail users: " + filtered);

        // Soft Delete
        System.out.println("\n--- 2. Soft Delete ---");
        var entity = new SoftDeletableEntity(1L, "Important data", false, null);
        var deleted = entity.markDeleted();
        var restored = deleted.restore();
        System.out.println("  Original: deleted=" + entity.deleted());
        System.out.println("  Deleted: deleted=" + deleted.deleted() + " at " + deleted.deletedAt());
        System.out.println("  Restored: deleted=" + restored.deleted());

        // Optimistic Locking
        System.out.println("\n--- 3. Optimistic Locking ---");
        var product = new OptimisticLockingExample.Product(1L, "Laptop", 999.99, 1);
        try {
            var staleProduct = new OptimisticLockingExample.Product(1L, "Laptop", 899.99, 0);
            OptimisticLockingExample.update(product, staleProduct);
        } catch (RuntimeException e) {
            System.out.println("  " + e.getMessage());
        }

        System.out.println("\n  Database practices showcase loaded. See source code for detailed documentation.");
    }
}

