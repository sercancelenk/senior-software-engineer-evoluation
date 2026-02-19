# 🚀 Senior Developer Bootcamp

**Mid-Level'dan Senior-Level'a Geçiş İçin Kapsamlı Uygulamalı Eğitim**

> *"Senior olmak sadece yıl saymak değil — derinlemesine bilgi, doğru karar verme yeteneği ve etki alanını genişletmektir."*

---

## 📋 İçindekiler

- [Genel Bakış](#-genel-bakış)
- [Hedef Kitle](#-hedef-kitle)
- [Teknoloji Stack'i](#-teknoloji-stacki)
- [Modüller](#-modüller-35-modül)
- [Başlarken](#-başlarken)
- [Proje Yapısı](#-proje-yapısı)
- [Nasıl Çalışılır?](#-nasıl-çalışılır)
- [Öğrenme Yol Haritası](#-öğrenme-yol-haritası)
- [Katkıda Bulunma](#-katkıda-bulunma)

---

## 🎯 Genel Bakış

Bu bootcamp, bir Java developer'ın **mid-level'dan senior-level'a** geçişi için ihtiyaç duyduğu **tüm teknik konuları** tek bir projede toplar. Her modül:

- ✅ **Çalıştırılabilir Java kodu** içerir (`main` method ile)
- ✅ **ASCII diagram'lar** ile konseptleri görselleştirir
- ✅ **Best practice & anti-pattern** karşılaştırmaları sunar
- ✅ **Türkçe açıklamalar** ile anlaşılırlığı artırır
- ✅ **Production-ready** bilgiler ve pratik örnekler barındırır

## 👤 Hedef Kitle

| Seviye | Bu Bootcamp Sana Uygun mu? |
|--------|---------------------------|
| Junior (0-2 yıl) | ⚠️ Bazı konular ileri düzey olabilir, ama yol haritası olarak çok faydalı |
| **Mid-Level (2-5 yıl)** | ✅ **TAM SANA GÖRE!** Senior'a geçiş için eksiklerini tamamla |
| Senior (5+ yıl) | ✅ Bilgini tazele, eksiklerini bul, mentorluk için referans olarak kullan |

## 🛠 Teknoloji Stack'i

| Teknoloji | Versiyon | Kullanım |
|-----------|----------|----------|
| **Java** | 21 (LTS) | Ana programlama dili |
| **Maven** | 3.9+ | Build & dependency management |
| **Spring Boot** | 3.2.x | Web framework (Modül 8, 29) |
| **JUnit 5** | 5.10.x | Test framework |
| **Mockito** | 5.10.x | Mocking framework |
| **AssertJ** | 3.25.x | Fluent assertions |
| **Lombok** | 1.18.x | Boilerplate reduction |
| **SLF4J + Logback** | 2.0.x | Logging |

---

## 📚 Modüller (35 Modül)

### 🔵 Temel Yazılım Mühendisliği (Modül 1-6)

| # | Modül | Konular | Zorluk |
|---|-------|---------|--------|
| 01 | **[OOP & SOLID Principles](01-oop-solid-principles/)** | 4 OOP pillar, SOLID prensipleri, inheritance vs composition | ⭐⭐ |
| 02 | **[Design Patterns](02-design-patterns/)** | GoF patterns: Creational, Structural, Behavioral | ⭐⭐⭐ |
| 03 | **[Clean Code](03-clean-code/)** | Naming, functions, error handling, comments, formatting | ⭐⭐ |
| 04 | **[Data Structures](04-data-structures/)** | List, Map, Set, Tree, Graph, Trie, Heap | ⭐⭐⭐ |
| 05 | **[Algorithms](05-algorithms/)** | Sorting, searching, graph algorithms, dynamic programming | ⭐⭐⭐ |
| 06 | **[Concurrency & Multithreading](06-concurrency-multithreading/)** | Thread safety, locks, atomic ops, CompletableFuture, executors | ⭐⭐⭐⭐ |

### 🟢 Sistem Tasarımı & Mimari (Modül 7-8, 28)

| # | Modül | Konular | Zorluk |
|---|-------|---------|--------|
| 07 | **[System Design](07-system-design/)** | Scalability, load balancing, CDN, database scaling, message queues | ⭐⭐⭐⭐ |
| 08 | **[Spring Boot Essentials](08-spring-boot-essentials/)** | REST API, DTOs, validation, exception handling, service layer | ⭐⭐⭐ |
| 28 | **[Software Architecture](28-software-architecture/)** | Hexagonal, Clean Architecture, Modular Monolith, Strangler Fig, ACL | ⭐⭐⭐⭐ |

### 🟡 Veri & Mesajlaşma (Modül 9-11, 30)

| # | Modül | Konular | Zorluk |
|---|-------|---------|--------|
| 09 | **[Message Queues](09-message-queues/)** | Kafka, RabbitMQ, pub/sub, message ordering, dead letter | ⭐⭐⭐ |
| 10 | **[Cache Strategies](10-cache-strategies/)** | Cache-aside, write-through, TTL, eviction, Redis patterns | ⭐⭐⭐ |
| 11 | **[Database Practices](11-database-practices/)** | ACID, indexing, normalization, migration, connection pooling | ⭐⭐⭐ |
| 30 | **[Advanced Database](30-advanced-database/)** | Sharding, partitioning, replication, NoSQL, multi-tenancy, query optimization | ⭐⭐⭐⭐ |

### 🟠 İleri Düzey Geliştirme (Modül 12-13, 25-27)

| # | Modül | Konular | Zorluk |
|---|-------|---------|--------|
| 12 | **[Domain-Driven Design](12-ddd/)** | Bounded Context, Aggregates, Value Objects, Domain Events | ⭐⭐⭐⭐ |
| 13 | **[Reactive Programming](13-reactive-programming/)** | Reactive Manifesto, backpressure, Mono/Flux patterns | ⭐⭐⭐⭐ |
| 25 | **[Functional Programming](25-functional-programming/)** | Pure functions, monads (Optional/Either), sealed classes, pattern matching | ⭐⭐⭐⭐ |
| 26 | **[Event-Driven Architecture](26-event-driven-architecture/)** | Event Sourcing, CQRS, Saga Pattern, Outbox Pattern, idempotency | ⭐⭐⭐⭐⭐ |
| 27 | **[Distributed Systems](27-distributed-systems/)** | CAP theorem, Raft consensus, vector clocks, consistent hashing | ⭐⭐⭐⭐⭐ |

### 🔴 Production & Operasyon (Modül 14-19, 29, 31-34)

| # | Modül | Konular | Zorluk |
|---|-------|---------|--------|
| 14 | **[Testing Strategies](14-testing-strategies/)** | Unit, integration, mocking, TDD, BDD | ⭐⭐⭐ |
| 15 | **[Microservices Patterns](15-microservices-patterns/)** | Circuit breaker, bulkhead, retry, service mesh | ⭐⭐⭐⭐ |
| 16 | **[Security Practices](16-security-practices/)** | OWASP Top 10, password hashing, encryption, JWT | ⭐⭐⭐ |
| 17 | **[Observability & Logging](17-observability-logging-alerts/)** | Structured logging, metrics, tracing, alerting | ⭐⭐⭐ |
| 18 | **[CI/CD Knowledge](18-cicd-knowledge/)** | Pipeline design, GitFlow, semantic versioning | ⭐⭐⭐ |
| 19 | **[Kubernetes Knowledge](19-kubernetes-knowledge/)** | Pods, Services, Deployments, HPA, resource management | ⭐⭐⭐ |
| 29 | **[Advanced Spring](29-advanced-spring/)** | Bean lifecycle, AOP, transaction management, auto-configuration | ⭐⭐⭐⭐ |
| 31 | **[Network & Protocols](31-network-protocols/)** | TCP/IP, HTTP/2-3, TLS, WebSocket, gRPC, DNS | ⭐⭐⭐⭐ |
| 32 | **[Real-World Patterns](32-real-world-patterns/)** | Rate limiting, retry w/ backoff, feature flags, DLQ, graceful degradation | ⭐⭐⭐⭐ |
| 33 | **[Advanced Testing](33-advanced-testing/)** | Contract testing, mutation testing, chaos engineering, load testing | ⭐⭐⭐⭐ |
| 34 | **[DevOps & IaC](34-devops-iac/)** | Terraform, Docker best practices, GitOps, ArgoCD, secrets management | ⭐⭐⭐⭐ |

### 🟣 JVM & Performans (Modül 22, 24)

| # | Modül | Konular | Zorluk |
|---|-------|---------|--------|
| 22 | **[Performance Tuning](22-performance-tuning/)** | String/Collection/Stream optimization, JVM tuning, profiling | ⭐⭐⭐⭐ |
| 24 | **[JVM Internals](24-jvm-internals/)** | Memory model, GC (G1/ZGC), JIT, class loading, virtual threads | ⭐⭐⭐⭐⭐ |

### ⚪ Ekstra Bilgi Alanları (Modül 20-21, 23, 35)

| # | Modül | Konular | Zorluk |
|---|-------|---------|--------|
| 20 | **[AI & Generative AI](20-ai-generative-ai/)** | LLM basics, prompt engineering, RAG, AI integration | ⭐⭐⭐ |
| 21 | **[API Design](21-api-design/)** | REST maturity, HATEOAS, GraphQL, gRPC, versioning | ⭐⭐⭐ |
| 23 | **[Statistics Basics](23-statistics-basics/)** | Descriptive stats, percentiles (p50/p95/p99), A/B testing, Bayesian | ⭐⭐ |
| 35 | **[Tech Leadership](35-tech-leadership/)** | ADR, RFC, tech debt, code review, incident management, career growth | ⭐⭐⭐ |

---

## 🏁 Başlarken

### Gereksinimler

- **Java 21** (LTS) — [Download](https://adoptium.net/)
- **Maven 3.9+** — [Download](https://maven.apache.org/download.cgi)
- **Git** — [Download](https://git-scm.com/)

### Kurulum

```bash
# Repo'yu klonla
git clone https://github.com/<your-username>/senior-developer-bootcamp.git
cd senior-developer-bootcamp

# Java versiyonunu kontrol et
java -version   # 21+ olmalı

# Projeyi derle
mvn clean compile

# Belirli bir modülü çalıştır
cd 01-oop-solid-principles
mvn exec:java -Dexec.mainClass="com.bootcamp.oop.solid.SolidPrinciplesShowcase"
```

### Hızlı Test

```bash
# Tüm projeyi derle
mvn clean compile

# Belirli bir modülü derle
mvn compile -pl 07-system-design

# Testleri çalıştır
mvn test
```

---

## 📁 Proje Yapısı

```
senior-developer-bootcamp/
├── pom.xml                          # Parent POM (tüm modülleri yönetir)
├── .gitignore                       # Git ignore rules
├── README.md                        # Bu dosya
│
├── 01-oop-solid-principles/         # OOP 4 Pillar + SOLID
│   ├── pom.xml
│   └── src/main/java/com/bootcamp/oop/
│       ├── pillars/OopPillarsShowcase.java
│       └── solid/SolidPrinciplesShowcase.java
│
├── 02-design-patterns/              # GoF Design Patterns
│   └── src/main/java/com/bootcamp/patterns/
│
├── 03-clean-code/                   # Clean Code Practices
├── 04-data-structures/              # Veri Yapıları
├── 05-algorithms/                   # Algoritmalar
├── 06-concurrency-multithreading/   # Eşzamanlılık
├── 07-system-design/                # Sistem Tasarımı
├── 08-spring-boot-essentials/       # Spring Boot
│   └── src/main/java/com/bootcamp/springboot/
│       ├── SpringBootShowcase.java
│       ├── controller/ProductController.java
│       ├── dto/CreateProductRequest.java
│       ├── exception/GlobalExceptionHandler.java
│       └── service/ProductService.java
│
├── 09-message-queues/               # Kafka, RabbitMQ
├── 10-cache-strategies/             # Cache Stratejileri
├── 11-database-practices/           # Database Best Practices
├── 12-ddd/                          # Domain-Driven Design
├── 13-reactive-programming/         # Reactive Programming
├── 14-testing-strategies/           # Test Stratejileri
├── 15-microservices-patterns/       # Microservice Patterns
├── 16-security-practices/           # Güvenlik
├── 17-observability-logging-alerts/ # Observability
├── 18-cicd-knowledge/               # CI/CD
├── 19-kubernetes-knowledge/         # Kubernetes
├── 20-ai-generative-ai/            # AI & GenAI
├── 21-api-design/                   # API Tasarımı
├── 22-performance-tuning/           # Performans
├── 23-statistics-basics/            # İstatistik
├── 24-jvm-internals/                # JVM Deep Dive
├── 25-functional-programming/       # Fonksiyonel Programlama
├── 26-event-driven-architecture/    # Event Sourcing, CQRS
├── 27-distributed-systems/          # Dağıtık Sistemler
├── 28-software-architecture/        # Mimari Patterns
├── 29-advanced-spring/              # İleri Spring
├── 30-advanced-database/            # İleri Database
├── 31-network-protocols/            # Network & Protokoller
├── 32-real-world-patterns/          # Production Patterns
├── 33-advanced-testing/             # İleri Test
├── 34-devops-iac/                   # DevOps & IaC
└── 35-tech-leadership/              # Teknik Liderlik
```

---

## 📖 Nasıl Çalışılır?

### 1. Oku → Anla → Çalıştır
Her modüldeki `*Showcase.java` dosyasını açın. Kod içindeki Türkçe yorumları ve ASCII diagram'ları okuyun, ardından `main` metodunu çalıştırarak çıktıyı inceleyin.

### 2. Değiştir → Dene
Kodu değiştirerek farklı senaryoları deneyin. Örneğin:
- Design pattern'larda farklı bir senaryo ekleyin
- Rate limiter'ın parametrelerini değiştirin
- Consistent hashing'e yeni node ekleyip dağılımı gözlemleyin

### 3. Derinleştir
Her modülde belirtilen kavramları daha derinlemesine araştırın. Modüllerdeki referanslar ve anahtar kelimeler bu konuda size yol gösterecektir.

### 4. Uygula
Öğrendiğiniz konseptleri kendi projelerinizde uygulayın. Her modül, production'da karşılaşacağınız gerçek dünya senaryolarına odaklanır.

---

## 🗺 Öğrenme Yol Haritası

### Hafta 1-2: Temeller
```
01 → OOP & SOLID          (2 gün)
02 → Design Patterns       (3 gün)
03 → Clean Code            (1 gün)
04 → Data Structures       (2 gün)
05 → Algorithms            (2 gün)
```

### Hafta 3-4: Java İleri Düzey
```
06 → Concurrency           (3 gün)
24 → JVM Internals         (2 gün)
25 → Functional Programming(2 gün)
22 → Performance Tuning    (2 gün)
```

### Hafta 5-6: Spring & Veri
```
08 → Spring Boot           (2 gün)
29 → Advanced Spring       (2 gün)
11 → Database Practices    (2 gün)
30 → Advanced Database     (2 gün)
10 → Cache Strategies      (1 gün)
09 → Message Queues        (1 gün)
```

### Hafta 7-8: Mimari & Design
```
07 → System Design         (3 gün)
28 → Software Architecture (2 gün)
12 → DDD                   (2 gün)
21 → API Design            (1 gün)
26 → Event-Driven Arch.    (2 gün)
```

### Hafta 9-10: Dağıtık Sistemler & Production
```
27 → Distributed Systems   (3 gün)
15 → Microservices         (2 gün)
13 → Reactive Programming  (2 gün)
32 → Real-World Patterns   (2 gün)
31 → Network & Protocols   (1 gün)
```

### Hafta 11-12: Kalite, Operasyon & Liderlik
```
14 → Testing Strategies    (1 gün)
33 → Advanced Testing      (2 gün)
16 → Security              (1 gün)
17 → Observability         (1 gün)
18 → CI/CD                 (1 gün)
19 → Kubernetes            (1 gün)
34 → DevOps & IaC          (1 gün)
20 → AI & GenAI            (1 gün)
23 → Statistics            (1 gün)
35 → Tech Leadership       (1 gün)
```

---

## 📊 Senior Developer Yetkinlik Matrisi

Bu bootcamp'i tamamladıktan sonra aşağıdaki yetkinliklere sahip olmalısınız:

```
Teknik Derinlik          ████████████████████ 100%
├── OOP & SOLID          ██████████████████░░  90%
├── Design Patterns      ████████████████████ 100%
├── Data Structures      ████████████████████ 100%
├── Concurrency          ████████████████████ 100%
└── JVM Internals        ████████████████████ 100%

Sistem Tasarımı          ████████████████████ 100%
├── System Design        ████████████████████ 100%
├── Architecture         ████████████████████ 100%
├── Distributed Systems  ████████████████████ 100%
└── Database Design      ████████████████████ 100%

Production Readiness     ████████████████████ 100%
├── Testing              ████████████████████ 100%
├── Observability        ████████████████████ 100%
├── Security             ████████████████████ 100%
├── CI/CD & K8s          ████████████████████ 100%
└── DevOps               ████████████████████ 100%

Soft Skills              ████████████████████ 100%
├── Tech Leadership      ████████████████████ 100%
├── Code Review          ████████████████████ 100%
├── Decision Making      ████████████████████ 100%
└── Incident Management  ████████████████████ 100%
```

---

## 🔑 Önemli Kurallar

> **1. "Bilmek" ile "Uygulamak" farklıdır.**
> Her konsepti mutlaka kendi elinizle kodlayın.

> **2. "Her şeyi bilmek" gerekmez.**
> Trade-off analizi yapabilmek, her detayı ezbere bilmekten daha değerlidir.

> **3. "Basit tut" her zaman geçerlidir.**
> Over-engineering, under-engineering kadar zararlıdır.

> **4. Production = gerçek sınav.**
> Teorik bilgi, production incident'larında test edilir.

---

## 📚 Ek Kaynaklar

### Kitaplar
| Kitap | Yazar | Konu |
|-------|-------|------|
| Designing Data-Intensive Applications | Martin Kleppmann | Distributed Systems |
| Clean Architecture | Robert C. Martin | Software Architecture |
| Java Concurrency in Practice | Brian Goetz | Concurrency |
| Effective Java | Joshua Bloch | Java Best Practices |
| Release It! | Michael Nygard | Production Readiness |
| Domain-Driven Design | Eric Evans | DDD |
| Building Microservices | Sam Newman | Microservices |
| System Design Interview | Alex Xu | System Design |
| The Staff Engineer's Path | Tanya Reilly | Career Growth |

### Online Kaynaklar
- [Java 21 Documentation](https://docs.oracle.com/en/java/javase/21/)
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Martin Fowler's Blog](https://martinfowler.com/)
- [ByteByteGo (System Design)](https://bytebytego.com/)
- [Baeldung (Java/Spring)](https://www.baeldung.com/)

---

## 🤝 Katkıda Bulunma

1. Bu repo'yu fork edin
2. Feature branch oluşturun (`git checkout -b feature/yeni-modul`)
3. Değişikliklerinizi commit edin (`git commit -m 'feat: yeni modül eklendi'`)
4. Branch'inizi push edin (`git push origin feature/yeni-modul`)
5. Pull Request açın

---

## 📄 Lisans

Bu proje eğitim amaçlıdır. Kişisel ve ticari olmayan kullanım için serbesttir.

---

<p align="center">
  <b>🎯 Hedefiniz Senior Developer olmak mı? Doğru yerdesiniz!</b><br>
  <i>Her gün bir modül, 12 haftada Senior seviye.</i>
</p>

