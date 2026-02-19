package com.bootcamp.testing;

import java.util.*;

/**
 * ============================================================================
 * TEST STRATEJİLERİ - Senior Developer Bootcamp
 * ============================================================================
 *
 * TEST PİRAMİDİ:
 *
 *            /\
 *           /  \       E2E Tests (az, yavaş, pahalı)
 *          /    \
 *         /------\     Integration Tests (orta)
 *        /        \
 *       /----------\   Unit Tests (çok, hızlı, ucuz)
 *      /______________\
 *
 * 1. UNIT TEST
 *    - Tek bir sınıf/metot test eder
 *    - Bağımlılıklar mock'lanır
 *    - Çok hızlı (ms cinsinden)
 *    - Tüm edge case'ler test edilir
 *
 * 2. INTEGRATION TEST
 *    - Birden fazla component birlikte test edilir
 *    - Veritabanı, mesaj kuyruğu gibi external services
 *    - Testcontainers ile gerçek dependency'ler
 *
 * 3. E2E TEST
 *    - Tüm sistem uçtan uca
 *    - Yavaş, bakımı zor
 *    - Kritik akışlar için
 *
 * TEST YAKLAŞIMLARI:
 * - TDD (Test-Driven Development): Red → Green → Refactor
 * - BDD (Behavior-Driven Development): Given → When → Then
 * - Property-Based Testing: Rastgele input ile test
 * ============================================================================
 */
public class TestingShowcase {

    // ========================================================================
    // TESTABLE CODE - Test edilebilir kod yazma
    // ========================================================================

    // Dependency injection ile test edilebilir
    interface PriceCalculator {
        double calculate(double basePrice, int quantity);
    }

    interface DiscountProvider {
        double getDiscount(String customerId);
    }

    interface TaxCalculator {
        double calculateTax(double amount, String region);
    }

    // ✅ Test edilebilir sınıf
    static class OrderPriceService {
        private final DiscountProvider discountProvider;
        private final TaxCalculator taxCalculator;

        // Constructor injection - mock'lanabilir
        OrderPriceService(DiscountProvider discountProvider, TaxCalculator taxCalculator) {
            this.discountProvider = discountProvider;
            this.taxCalculator = taxCalculator;
        }

        double calculateTotalPrice(String customerId, String region,
                                   double unitPrice, int quantity) {
            // Business logic
            double subtotal = unitPrice * quantity;
            double discount = discountProvider.getDiscount(customerId);
            double discountedPrice = subtotal * (1 - discount);
            double tax = taxCalculator.calculateTax(discountedPrice, region);
            return discountedPrice + tax;
        }
    }

    // ========================================================================
    // TEST DOUBLES
    // ========================================================================

    /**
     * Test Double Türleri:
     *
     * 1. DUMMY   : Parametre doldurmak için, kullanılmaz
     * 2. STUB    : Sabit cevap döner
     * 3. SPY     : Gerçek implementasyonu sarar, çağrıları kaydeder
     * 4. MOCK    : Beklenen çağrıları verify eder
     * 5. FAKE    : Basitleştirilmiş çalışan implementasyon (in-memory DB gibi)
     */

    // Stub örneği
    static class StubDiscountProvider implements DiscountProvider {
        private final double fixedDiscount;

        StubDiscountProvider(double fixedDiscount) {
            this.fixedDiscount = fixedDiscount;
        }

        @Override
        public double getDiscount(String customerId) {
            return fixedDiscount;
        }
    }

    // Fake örneği - In-memory repository
    static class FakeUserRepository {
        private final Map<String, String> store = new HashMap<>();

        void save(String id, String name) { store.put(id, name); }
        Optional<String> findById(String id) { return Optional.ofNullable(store.get(id)); }
        void delete(String id) { store.remove(id); }
        int count() { return store.size(); }
    }

    // Spy örneği
    static class SpyEmailService {
        private final List<String> sentEmails = new ArrayList<>();

        void sendEmail(String to, String subject) {
            sentEmails.add(to + ":" + subject);
        }

        List<String> getSentEmails() { return Collections.unmodifiableList(sentEmails); }
        int getCallCount() { return sentEmails.size(); }
        boolean wasCalledWith(String to) {
            return sentEmails.stream().anyMatch(e -> e.startsWith(to + ":"));
        }
    }

    // ========================================================================
    // TEST NAMING CONVENTIONS
    // ========================================================================

    /**
     * İsimlendirme kalıpları:
     *
     * 1. methodName_scenario_expectedBehavior
     *    - calculateTotalPrice_withDiscount_returnsDiscountedPrice()
     *
     * 2. should_expectedBehavior_when_scenario
     *    - should_returnDiscountedPrice_when_customerHasDiscount()
     *
     * 3. given_precondition_when_action_then_result (BDD)
     *    - given_goldCustomer_when_orderPlaced_then_15PercentDiscount()
     */

    // ========================================================================
    // TESTING PATTERNS
    // ========================================================================

    /**
     * AAA Pattern (Arrange-Act-Assert):
     *
     * @Test
     * void calculateTotalPrice_withGoldCustomer_applies15PercentDiscount() {
     *     // Arrange
     *     var discountProvider = mock(DiscountProvider.class);
     *     when(discountProvider.getDiscount("gold-customer")).thenReturn(0.15);
     *     var taxCalc = mock(TaxCalculator.class);
     *     when(taxCalc.calculateTax(anyDouble(), eq("TR"))).thenReturn(18.0);
     *     var service = new OrderPriceService(discountProvider, taxCalc);
     *
     *     // Act
     *     double result = service.calculateTotalPrice("gold-customer", "TR", 100.0, 2);
     *
     *     // Assert
     *     assertThat(result).isEqualTo(188.0); // (200 * 0.85) + 18
     *     verify(discountProvider).getDiscount("gold-customer");
     * }
     *
     * Builder Pattern for Test Data:
     *
     * class UserTestBuilder {
     *     private String name = "Default Name";
     *     private String email = "default@test.com";
     *     private int age = 25;
     *
     *     static UserTestBuilder aUser() { return new UserTestBuilder(); }
     *     UserTestBuilder withName(String name) { this.name = name; return this; }
     *     UserTestBuilder withEmail(String email) { this.email = email; return this; }
     *     UserTestBuilder withAge(int age) { this.age = age; return this; }
     *     User build() { return new User(name, email, age); }
     * }
     *
     * Parameterized Tests:
     *
     * @ParameterizedTest
     * @CsvSource({
     *     "100.0, 1, 0.0,  118.0",
     *     "100.0, 2, 0.10, 212.4",
     *     "50.0,  3, 0.20, 141.6"
     * })
     * void calculateTotal_variousScenarios(double price, int qty,
     *                                      double discount, double expected) {
     *     // test body
     * }
     *
     * Spring Boot Test Slices:
     *
     * @WebMvcTest(ProductController.class) - Controller test only
     * @DataJpaTest - JPA/Repository test only
     * @SpringBootTest - Full context
     * @MockBean - Spring context'e mock inject
     * @Testcontainers - Docker ile gerçek DB/Kafka
     */

    // ========================================================================
    // TEST COVERAGE GUIDE
    // ========================================================================
    static void testCoverageGuide() {
        System.out.println("""
              TEST COVERAGE GUIDE:
              
              ┌──────────────────────┬─────────────────────────────────────┐
              │ Layer                │ Test Approach                       │
              ├──────────────────────┼─────────────────────────────────────┤
              │ Domain/Entity        │ Unit test (tüm iş mantığı)         │
              │ Service              │ Unit test + Mock dependencies       │
              │ Repository           │ Integration test (@DataJpaTest)    │
              │ Controller           │ @WebMvcTest + MockMvc              │
              │ External Service     │ WireMock / Testcontainers          │
              │ End-to-End           │ @SpringBootTest + TestRestTemplate │
              └──────────────────────┴─────────────────────────────────────┘
              
              WHAT TO TEST:
              ✅ Business logic (iş kuralları)
              ✅ Edge cases (sınır değerler)
              ✅ Error handling (hata durumları)
              ✅ Validation (input doğrulama)
              ✅ State transitions (durum geçişleri)
              
              WHAT NOT TO TEST:
              ❌ Getter/Setter (trivial code)
              ❌ Framework code (Spring, JPA)
              ❌ Third-party libraries
              ❌ Configuration files
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Testing Strategies Demo ===\n");

        // Test with Stub
        System.out.println("--- 1. Testing with Stub ---");
        var stubDiscount = new StubDiscountProvider(0.10); // %10 discount stub
        var taxCalc = (TaxCalculator) (amount, region) -> amount * 0.18; // Simple tax
        var service = new OrderPriceService(stubDiscount, taxCalc);

        double total = service.calculateTotalPrice("any-customer", "TR", 100.0, 2);
        System.out.println("  Total price: " + total); // (200 * 0.9) + (180 * 0.18) = 180 + 32.4 = 212.4

        // Test with Fake
        System.out.println("\n--- 2. Testing with Fake Repository ---");
        var fakeRepo = new FakeUserRepository();
        fakeRepo.save("1", "Alice");
        fakeRepo.save("2", "Bob");
        System.out.println("  Count: " + fakeRepo.count());
        System.out.println("  Find 1: " + fakeRepo.findById("1"));
        fakeRepo.delete("1");
        System.out.println("  After delete, count: " + fakeRepo.count());

        // Test with Spy
        System.out.println("\n--- 3. Testing with Spy ---");
        var spyEmail = new SpyEmailService();
        spyEmail.sendEmail("user@test.com", "Welcome!");
        spyEmail.sendEmail("admin@test.com", "New user registered");
        System.out.println("  Call count: " + spyEmail.getCallCount());
        System.out.println("  Was called with user@test.com: " + spyEmail.wasCalledWith("user@test.com"));
        System.out.println("  Was called with unknown@test.com: " + spyEmail.wasCalledWith("unknown@test.com"));

        testCoverageGuide();
    }
}

