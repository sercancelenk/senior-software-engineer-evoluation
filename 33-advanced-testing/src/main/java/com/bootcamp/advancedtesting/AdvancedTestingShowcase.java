package com.bootcamp.advancedtesting;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.stream.*;

/**
 * ============================================================================
 * ADVANCED TESTING & QUALITY - Senior Developer Bootcamp
 * ============================================================================
 *
 * İÇİNDEKİLER:
 * 1. Test Pyramid & Testing Strategy
 * 2. Contract Testing (Consumer-Driven Contracts)
 * 3. Property-Based Testing
 * 4. Mutation Testing
 * 5. Chaos Engineering
 * 6. Load & Performance Testing
 * 7. Test Architecture Patterns
 * 8. Test Data Management
 * ============================================================================
 */
public class AdvancedTestingShowcase {

    // ========================================================================
    // 1. TEST PYRAMID & STRATEGY
    // ========================================================================
    static void testPyramid() {
        System.out.println("=== 1. Test Pyramid & Strategy ===\n");

        System.out.println("""
              TEST PYRAMID:
                         ╱╲
                        ╱  ╲
                       ╱ E2E╲       → Az (slow, fragile, expensive)
                      ╱──────╲      → Selenium, Playwright, Cypress
                     ╱ Integr. ╲    → Orta (API, DB, messaging)
                    ╱────────────╲   → Testcontainers, MockServer
                   ╱    Unit      ╲  → Çok (fast, isolated, cheap)
                  ╱────────────────╲ → JUnit5, Mockito, AssertJ
              
              MODERN TEST STRATEGY:
              ┌────────────────────┬──────┬──────────┬──────────────────┐
              │ Tier               │ %    │ Speed    │ Araçlar          │
              ├────────────────────┼──────┼──────────┼──────────────────┤
              │ Unit Tests         │ 70%  │ <1ms     │ JUnit5, Mockito  │
              │ Integration Tests  │ 20%  │ 1-10s    │ Testcontainers   │
              │ Contract Tests     │ 5%   │ 1-5s     │ Pact, Spring CC  │
              │ E2E Tests          │ 5%   │ 10-60s   │ Playwright       │
              └────────────────────┴──────┴──────────┴──────────────────┘
              
              TEST QUADRANTS:
              ┌─────────────────────────┬─────────────────────────┐
              │ Q2: Business-facing     │ Q3: Business-facing     │
              │ (Automated)             │ (Manual)                │
              │ • Acceptance tests      │ • Exploratory testing   │
              │ • Story tests           │ • Usability testing     │
              │ • Prototypes            │ • UAT                   │
              ├─────────────────────────┼─────────────────────────┤
              │ Q1: Technology-facing   │ Q4: Technology-facing   │
              │ (Automated)             │ (Tools)                 │
              │ • Unit tests            │ • Performance tests     │
              │ • Integration tests     │ • Load tests            │
              │ • Component tests       │ • Security tests        │
              └─────────────────────────┴─────────────────────────┘
              """);
    }

    // ========================================================================
    // 2. CONTRACT TESTING
    // ========================================================================
    static void contractTesting() {
        System.out.println("=== 2. Contract Testing ===\n");

        System.out.println("""
              CONSUMER-DRIVEN CONTRACT TESTING:
              
              Problem: Microservice API değişikliği consumer'ları bozabilir
              
              ┌──────────┐  contract  ┌──────────┐
              │ Consumer │ ─────────→ │ Provider │
              │ (Client) │ ←───────── │ (Server) │
              │          │  "Bu API'yi│          │
              │          │  böyle kul-│          │
              │          │  lanıyorum"│          │
              └──────────┘            └──────────┘
              
              PACT WORKFLOW:
              1. Consumer, beklentilerini (pact) tanımlar
              2. Consumer testleri çalışır → pact dosyası üretir
              3. Pact dosyası Pact Broker'a yüklenir
              4. Provider, pact'lara karşı kendi API'sini doğrular
              5. Provider testi başarısız → breaking change!
              
              SPRING CLOUD CONTRACT:
              // Producer side - contract DSL
              Contract.make {
                  request {
                      method 'GET'
                      url '/api/users/1'
                  }
                  response {
                      status 200
                      body([
                          id: 1,
                          name: "Ali",
                          email: "ali@example.com"
                      ])
                      headers {
                          contentType(applicationJson())
                      }
                  }
              }
              
              → Consumer'a auto-generated stub server
              → Producer'a auto-generated test
              
              CDC AVANTAJLARI:
              ✅ API breaking change'leri erken yakala
              ✅ Consumer ve provider bağımsız deploy
              ✅ Integration test yerine daha hızlı
              ❌ Setup ve maintenance maliyeti
              """);
    }

    // ========================================================================
    // 3. PROPERTY-BASED TESTING
    // ========================================================================

    // Basit property-based test framework
    @FunctionalInterface
    interface PropertyCheck<T> {
        boolean check(T value);
    }

    static <T> void checkProperty(String name, Supplier<T> generator,
                                   PropertyCheck<T> property, int iterations) {
        int passed = 0;
        T failingExample = null;

        for (int i = 0; i < iterations; i++) {
            T value = generator.get();
            if (property.check(value)) {
                passed++;
            } else {
                failingExample = value;
                break;
            }
        }

        if (failingExample != null) {
            System.out.println("  ❌ Property '" + name + "' FAILED for: " + failingExample);
        } else {
            System.out.println("  ✅ Property '" + name + "' passed (" + passed + " cases)");
        }
    }

    static void propertyBasedTesting() {
        System.out.println("\n=== 3. Property-Based Testing ===\n");

        System.out.println("""
              PROPERTY-BASED TESTING:
              → Belirli girdi yerine, rastgele girdilerle özellikleri doğrula
              → jqwik, QuickCheck (Haskell origin)
              
              ÖRNEK ÖZELLİKLER:
              • reverse(reverse(list)) == list
              • sort(list).length == list.length
              • encode(decode(x)) == x
              • a + b == b + a (commutativity)
              """);

        Random random = new Random();

        // Property: reverse(reverse(list)) == list
        checkProperty("reverse(reverse(list)) == list",
                () -> {
                    List<Integer> list = new ArrayList<>();
                    for (int i = 0; i < random.nextInt(20); i++) list.add(random.nextInt(100));
                    return list;
                },
                list -> {
                    List<Integer> reversed = new ArrayList<>(list);
                    Collections.reverse(reversed);
                    Collections.reverse(reversed);
                    return list.equals(reversed);
                },
                1000
        );

        // Property: sort(list).size == list.size
        checkProperty("sort(list).size == list.size",
                () -> {
                    List<Integer> list = new ArrayList<>();
                    for (int i = 0; i < random.nextInt(50); i++) list.add(random.nextInt(1000));
                    return list;
                },
                list -> {
                    List<Integer> sorted = new ArrayList<>(list);
                    Collections.sort(sorted);
                    return sorted.size() == list.size();
                },
                1000
        );

        // Property: sorted list is always in order
        checkProperty("sorted list is monotonically increasing",
                () -> {
                    List<Integer> list = new ArrayList<>();
                    for (int i = 0; i < random.nextInt(50) + 1; i++) list.add(random.nextInt(1000));
                    return list;
                },
                list -> {
                    List<Integer> sorted = list.stream().sorted().toList();
                    for (int i = 1; i < sorted.size(); i++) {
                        if (sorted.get(i) < sorted.get(i - 1)) return false;
                    }
                    return true;
                },
                1000
        );

        // Property: addition is commutative
        checkProperty("a + b == b + a",
                () -> new int[]{random.nextInt(10000), random.nextInt(10000)},
                arr -> arr[0] + arr[1] == arr[1] + arr[0],
                10000
        );
    }

    // ========================================================================
    // 4. MUTATION TESTING
    // ========================================================================
    static void mutationTesting() {
        System.out.println("\n=== 4. Mutation Testing ===\n");

        System.out.println("""
              MUTATION TESTING:
              Test kalitesini test'leri mutasyona uğratarak ölç.
              
              ÇALIŞMA PRENSİBİ:
              1. Kaynak kodda küçük değişiklikler (mutant) yap
              2. Testleri çalıştır
              3. Test fail ederse → Mutant "killed" (iyi!)
              4. Test pass ederse → Mutant "survived" (test zayıf!)
              
              MUTASYON TİPLERİ:
              ┌──────────────────────┬──────────────────────────────┐
              │ Orijinal             │ Mutant                       │
              ├──────────────────────┼──────────────────────────────┤
              │ a > b                │ a >= b, a < b, a == b        │
              │ a + b                │ a - b, a * b                 │
              │ return true          │ return false                 │
              │ if (condition)       │ if (!condition)              │
              │ object.method()      │ (removed)                    │
              │ i++                  │ i--                          │
              └──────────────────────┴──────────────────────────────┘
              
              ARAÇ: PITest (Java)
              
              <plugin>
                  <groupId>org.pitest</groupId>
                  <artifactId>pitest-maven</artifactId>
                  <version>1.15.0</version>
                  <configuration>
                      <targetClasses>com.example.*</targetClasses>
                      <mutationThreshold>80</mutationThreshold>
                  </configuration>
              </plugin>
              
              mvn org.pitest:pitest-maven:mutationCoverage
              
              METRİKLER:
              Mutation Score = killed / total mutants × 100%
              → %80+ iyi, %90+ mükemmel
              → Line coverage %100 ama mutation score %50 olabilir!
              """);

        // Mutation testing simulation
        System.out.println("  Mutation Testing Simulation:");

        // Original code
        Function<Integer, Boolean> isAdult = age -> age >= 18;

        // Mutant 1: >= → >
        Function<Integer, Boolean> mutant1 = age -> age > 18;

        // Test cases
        record TestCase(int age, boolean expected) {}
        List<TestCase> tests = List.of(
                new TestCase(17, false),
                new TestCase(18, true),  // Bu boundary test mutant1'i yakalar!
                new TestCase(25, true)
        );

        // Check original
        boolean originalPasses = tests.stream().allMatch(t -> isAdult.apply(t.age()) == t.expected());
        System.out.println("  Original passes all tests: " + originalPasses);

        // Check mutant
        boolean mutantSurvives = tests.stream().allMatch(t -> mutant1.apply(t.age()) == t.expected());
        System.out.println("  Mutant (>= → >) survives: " + mutantSurvives);
        System.out.println("  → " + (mutantSurvives ? "❌ Mutant survived! Test zayıf!" : "✅ Mutant killed! Boundary test iyi!"));
    }

    // ========================================================================
    // 5. CHAOS ENGINEERING
    // ========================================================================
    static void chaosEngineering() {
        System.out.println("\n=== 5. Chaos Engineering ===\n");

        System.out.println("""
              CHAOS ENGINEERING PRENSİPLERİ:
              1. Steady state hipotezini tanımla
              2. Gerçek dünya olaylarını simüle et
              3. Production'da dene (kontrollü!)
              4. Blast radius'u minimize et
              5. Otomatize et
              
              CHAOS EXPERIMENTS:
              ┌────────────────────────┬──────────────────────────────────┐
              │ Deney                  │ Ne test edilir?                  │
              ├────────────────────────┼──────────────────────────────────┤
              │ Kill container/pod     │ Self-healing, restart policy     │
              │ Network latency inject │ Timeout handling, retry logic    │
              │ CPU/Memory stress      │ Autoscaling, resource limits     │
              │ Kill availability zone │ Multi-AZ failover               │
              │ DNS failure            │ DNS cache, fallback              │
              │ Disk full              │ Log rotation, alerting           │
              │ Clock skew             │ Time-dependent logic             │
              │ Database failover      │ Connection retry, read replica   │
              └────────────────────────┴──────────────────────────────────┘
              
              ARAÇLAR:
              ┌─────────────────────┬──────────────────────────────────┐
              │ Chaos Monkey        │ Random instance termination      │
              │ Litmus Chaos        │ Kubernetes-native chaos          │
              │ Gremlin             │ Enterprise chaos platform        │
              │ Chaos Mesh          │ K8s chaos engineering            │
              │ Toxiproxy           │ Network condition simulation     │
              └─────────────────────┴──────────────────────────────────┘
              
              GAME DAYS:
              → Planlı chaos experiment seansları
              → Tüm ekip hazır, runbook mevcut
              → Blast radius sınırlı
              → Öğrenimler dokümante edilir
              """);
    }

    // ========================================================================
    // 6. LOAD & PERFORMANCE TESTING
    // ========================================================================
    static void loadTesting() {
        System.out.println("=== 6. Load & Performance Testing ===\n");

        System.out.println("""
              TEST TÜRLERİ:
              ┌────────────────┬──────────────────────────────────────────┐
              │ Load Test      │ Beklenen yük altında performans ölç     │
              │ Stress Test    │ Kırılma noktasını bul (limit)           │
              │ Spike Test     │ Ani trafik artışına tepki               │
              │ Soak Test      │ Uzun süre sabit yük (memory leak)       │
              │ Capacity Test  │ Kapasite planlaması                     │
              └────────────────┴──────────────────────────────────────────┘
              
              ARAÇLAR:
              ┌──────────────┬──────────────────────────────────────────┐
              │ Gatling       │ Scala DSL, detailed reports (Java apps) │
              │ k6            │ JavaScript, modern, developer-friendly  │
              │ JMeter        │ GUI, protocol support (legacy)          │
              │ Locust        │ Python, distributed load                │
              │ wrk           │ CLI, simple HTTP benchmarking           │
              │ hey           │ CLI, Go-based HTTP load generator       │
              └──────────────┴──────────────────────────────────────────┘
              
              k6 ÖRNEK:
              import http from 'k6/http';
              import { check, sleep } from 'k6';
              
              export const options = {
                  stages: [
                      { duration: '30s', target: 100 },  // ramp-up
                      { duration: '1m', target: 100 },   // sustain
                      { duration: '30s', target: 0 },    // ramp-down
                  ],
                  thresholds: {
                      http_req_duration: ['p(95)<200'],  // p95 < 200ms
                      http_req_failed: ['rate<0.01'],    // <1% error
                  },
              };
              
              export default function() {
                  const res = http.get('http://api:8080/orders');
                  check(res, { 'status is 200': (r) => r.status === 200 });
                  sleep(1);
              }
              
              SLO METRICS:
              ✅ p50 latency (typical experience)
              ✅ p95 latency (SLO target)
              ✅ p99 latency (tail latency)
              ✅ Error rate (< 0.1%)
              ✅ Throughput (req/sec)
              ✅ Availability (99.9%+)
              """);
    }

    // ========================================================================
    // 7. TEST ARCHITECTURE PATTERNS
    // ========================================================================
    static void testArchitecturePatterns() {
        System.out.println("=== 7. Test Architecture Patterns ===\n");

        System.out.println("""
              1. ARRANGE-ACT-ASSERT (AAA):
              @Test
              void should_calculate_total_with_discount() {
                  // Arrange
                  var cart = new ShoppingCart();
                  cart.addItem("laptop", 1000);
                  cart.applyDiscount(10); // %10
                  
                  // Act
                  double total = cart.calculateTotal();
                  
                  // Assert
                  assertThat(total).isEqualTo(900.0);
              }
              
              2. GIVEN-WHEN-THEN (BDD):
              @Test
              void given_VIP_customer_when_ordering_then_free_shipping() {
                  // Given
                  Customer customer = Customer.vip("Ali");
                  Order order = new Order(customer);
                  
                  // When
                  order.calculateShipping();
                  
                  // Then
                  assertThat(order.getShippingCost()).isZero();
              }
              
              3. BUILDER PATTERN FOR TEST DATA:
              var order = OrderTestBuilder.anOrder()
                  .withCustomer("Ali")
                  .withItem("Laptop", 1, 15000)
                  .withDiscount(10)
                  .build();
              
              4. OBJECT MOTHER:
              var validUser = TestUsers.validUser();
              var adminUser = TestUsers.adminUser();
              var suspendedUser = TestUsers.suspendedUser();
              
              5. TEST FIXTURES:
              @ExtendWith(DatabaseExtension.class)
              @SqlScript("/test-data/orders.sql")
              class OrderRepositoryTest { ... }
              
              TESTCONTAINERS PATTERN:
              @Container
              static PostgreSQLContainer<?> postgres = 
                  new PostgreSQLContainer<>("postgres:16");
              
              @Container
              static KafkaContainer kafka = 
                  new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.0"));
              
              → Gerçek altyapı ile integration test
              → CI/CD'de Docker ile çalışır
              → No mocks needed for infrastructure!
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   ADVANCED TESTING & QUALITY                        ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        testPyramid();
        contractTesting();
        propertyBasedTesting();
        mutationTesting();
        chaosEngineering();
        loadTesting();
        testArchitecturePatterns();
    }
}

