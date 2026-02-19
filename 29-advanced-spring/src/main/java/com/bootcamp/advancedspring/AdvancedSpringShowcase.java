package com.bootcamp.advancedspring;

import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * ============================================================================
 * ADVANCED SPRING FRAMEWORK - Senior Developer Bootcamp
 * ============================================================================
 *
 * İÇİNDEKİLER:
 * 1. Bean Lifecycle Deep Dive
 * 2. Spring IoC Container Internals
 * 3. AOP (Aspect-Oriented Programming) Deep Dive
 * 4. Custom Annotations & Meta-Annotations
 * 5. Conditional Bean Registration
 * 6. Spring Security & OAuth2 Architecture
 * 7. Spring Event System
 * 8. Transaction Management Deep Dive
 * 9. Spring Boot Auto-Configuration
 * ============================================================================
 */
public class AdvancedSpringShowcase {

    // ========================================================================
    // 1. BEAN LIFECYCLE DEEP DIVE
    // ========================================================================
    static void beanLifecycle() {
        System.out.println("=== 1. Bean Lifecycle Deep Dive ===\n");

        System.out.println("""
              SPRING BEAN LIFECYCLE:
              
              ┌─────────────────────────────────────────────────────────┐
              │ 1. Instantiation                                        │
              │    → Constructor çağrılır                                │
              │                                                         │
              │ 2. Populate Properties                                  │
              │    → @Autowired, @Value inject edilir                   │
              │                                                         │
              │ 3. BeanNameAware.setBeanName()                         │
              │ 4. BeanFactoryAware.setBeanFactory()                   │
              │ 5. ApplicationContextAware.setApplicationContext()      │
              │                                                         │
              │ 6. BeanPostProcessor.postProcessBeforeInitialization() │
              │    → @PostConstruct burada çalışır                     │
              │                                                         │
              │ 7. InitializingBean.afterPropertiesSet()                │
              │ 8. Custom init-method                                   │
              │                                                         │
              │ 9. BeanPostProcessor.postProcessAfterInitialization()   │
              │    → AOP proxy'leri burada oluşturulur!                │
              │                                                         │
              │ ═══ Bean READY ═══                                      │
              │                                                         │
              │ 10. @PreDestroy                                         │
              │ 11. DisposableBean.destroy()                            │
              │ 12. Custom destroy-method                               │
              └─────────────────────────────────────────────────────────┘
              
              BEAN SCOPES:
              ┌──────────────┬───────────────────────────────────────────┐
              │ singleton    │ Default. Tek instance, container boyunca  │
              │ prototype    │ Her injection'da yeni instance            │
              │ request      │ Her HTTP request'te yeni (Web only)       │
              │ session      │ Her session'da yeni (Web only)            │
              │ application  │ ServletContext boyunca tek (Web only)     │
              └──────────────┴───────────────────────────────────────────┘
              
              ⚠️ SCOPE PROBLEMİ:
              Singleton bean'e prototype inject edilirse → hep aynı instance!
              Çözüm: @Lookup, ObjectProvider<T>, veya Provider<T>
              """);
    }

    // ========================================================================
    // 2. SPRING IoC CONTAINER INTERNALS
    // ========================================================================
    static void iocInternals() {
        System.out.println("=== 2. IoC Container Internals ===\n");

        System.out.println("""
              SPRING CONTAINER BAŞLATMA SÜRECİ:
              
              1. BeanDefinition Loading
                 → @ComponentScan, @Bean, XML parsing
                 → BeanDefinition nesneleri oluşturulur
              
              2. BeanFactoryPostProcessor
                 → BeanDefinition'ları DEĞİŞTİRİR
                 → PropertySourcesPlaceholderConfigurer (${...})
                 → ConfigurationClassPostProcessor (@Configuration)
              
              3. Bean Instantiation & Injection
                 → Constructor injection (önerilen!)
                 → Setter injection
                 → Field injection (@Autowired - kaçının!)
              
              4. BeanPostProcessor
                 → Bean INSTANCE'ları değiştirir/wrap eder
                 → AOP, @Async, @Transactional proxy'leri
                 → @Scheduled task'ları register eder
              
              INJECTION TİPLERİ KARŞILAŞTIRMA:
              ┌──────────────────┬────────────┬─────────────┬───────────┐
              │                  │ Constructor│ Setter      │ Field     │
              ├──────────────────┼────────────┼─────────────┼───────────┤
              │ Immutability     │ ✅         │ ❌          │ ❌        │
              │ Required deps    │ ✅         │ Optional    │ ❌        │
              │ Testability      │ ✅         │ ✅          │ ❌        │
              │ Circular deps    │ ❌ Fail    │ ⚠️ Possible │ ⚠️        │
              │ Final fields     │ ✅         │ ❌          │ ❌        │
              │ Recommended      │ ✅✅✅     │ ⚠️          │ ❌❌      │
              └──────────────────┴────────────┴─────────────┴───────────┘
              
              ✅ BEST PRACTICE: Constructor injection + final fields
              
              @Service
              public class OrderService {
                  private final OrderRepository repository;  // final!
                  private final PaymentGateway gateway;      // final!
                  
                  public OrderService(OrderRepository repo, PaymentGateway gw) {
                      this.repository = repo;
                      this.gateway = gw;
                  }
              }
              """);
    }

    // ========================================================================
    // 3. AOP DEEP DIVE
    // ========================================================================

    // Custom annotation for AOP demo
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Timed {}

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Retry { int maxAttempts() default 3; }

    // AOP proxy simulation (Spring AOP uses JDK Dynamic Proxy or CGLIB)
    @SuppressWarnings("unchecked")
    static <T> T createProxy(T target, Class<T> iface) {
        return (T) Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                new Class<?>[]{iface},
                (proxy, method, args) -> {
                    long start = System.nanoTime();
                    System.out.println("    [AOP] Before: " + method.getName());
                    try {
                        Object result = method.invoke(target, args);
                        System.out.println("    [AOP] After: " + method.getName() +
                                " (" + (System.nanoTime() - start) / 1_000_000 + "ms)");
                        return result;
                    } catch (Exception e) {
                        System.out.println("    [AOP] Exception: " + e.getCause().getMessage());
                        throw e.getCause();
                    }
                }
        );
    }

    interface GreetingService {
        String greet(String name);
    }

    static class SimpleGreetingService implements GreetingService {
        @Override
        public String greet(String name) { return "Hello, " + name + "!"; }
    }

    static void aopDeepDive() {
        System.out.println("=== 3. AOP Deep Dive ===\n");

        System.out.println("""
              AOP KAVRAMLARI:
              ┌─────────────────┬─────────────────────────────────────────┐
              │ Aspect          │ Cross-cutting concern modülü             │
              │ Join Point      │ Method çağrısı gibi kesme noktası       │
              │ Advice          │ Join point'te çalışacak kod              │
              │ Pointcut        │ Hangi join point'lerde çalışacağı       │
              │ Weaving         │ Aspect'i target'a bağlama (compile/run) │
              └─────────────────┴─────────────────────────────────────────┘
              
              ADVICE TİPLERİ:
              @Before    → Method'dan önce
              @After     → Method'dan sonra (her durumda)
              @AfterReturning → Başarılı dönüşte
              @AfterThrowing  → Exception'da
              @Around    → Method'u sarmalayarak (en güçlü)
              
              PROXY TİPLERİ:
              ┌──────────────────┬──────────────────────────────────────┐
              │ JDK Dynamic      │ Interface varsa kullanılır (default) │
              │ Proxy             │ java.lang.reflect.Proxy              │
              ├──────────────────┼──────────────────────────────────────┤
              │ CGLIB Proxy       │ Interface yoksa, subclass oluşturur │
              │                   │ final class/method proxy edilemez!  │
              └──────────────────┴──────────────────────────────────────┘
              
              ⚠️ SELF-INVOCATION TRAP:
              @Service
              class MyService {
                  @Transactional
                  public void methodA() { ... }
                  
                  public void methodB() {
                      this.methodA(); // ❌ Proxy bypass! @Transactional çalışmaz!
                  }
              }
              → Çözüm: Self-inject veya AopContext.currentProxy()
              """);

        // JDK Dynamic Proxy demo
        System.out.println("  JDK Dynamic Proxy Demo:");
        GreetingService proxy = createProxy(new SimpleGreetingService(), GreetingService.class);
        String result = proxy.greet("Senior Dev");
        System.out.println("  Result: " + result);
    }

    // ========================================================================
    // 4. SPRING EVENT SYSTEM
    // ========================================================================
    static void springEventSystem() {
        System.out.println("\n=== 4. Spring Event System ===\n");

        System.out.println("""
              SPRING EVENTS:
              
              // 1. Event tanımla
              public record OrderCreatedEvent(String orderId, double amount) {}
              
              // 2. Event yayınla
              @Service
              class OrderService {
                  @Autowired ApplicationEventPublisher publisher;
                  
                  public void createOrder(Order order) {
                      orderRepo.save(order);
                      publisher.publishEvent(new OrderCreatedEvent(
                          order.getId(), order.getTotal()));
                  }
              }
              
              // 3. Event dinle
              @Component
              class NotificationListener {
                  @EventListener
                  public void onOrderCreated(OrderCreatedEvent event) {
                      emailService.sendConfirmation(event.orderId());
                  }
                  
                  // Async listener
                  @Async
                  @EventListener
                  public void onOrderCreatedAsync(OrderCreatedEvent event) {
                      analyticsService.track(event);
                  }
                  
                  // Transactional event listener
                  @TransactionalEventListener(phase = AFTER_COMMIT)
                  public void afterCommit(OrderCreatedEvent event) {
                      // Transaction commit sonrası çalışır!
                      // DB'ye yazıldığından emin ol sonra event yayınla
                  }
              }
              
              BEST PRACTICES:
              ✅ @TransactionalEventListener(AFTER_COMMIT) → DB consistency
              ✅ @Async → Long-running işler için
              ✅ Event immutable olmalı (record kullan)
              ❌ Event içinde entity reference → sadece ID
              """);

        // Simple event bus simulation
        Map<Class<?>, List<java.util.function.Consumer<Object>>> listeners = new HashMap<>();

        // Register listener
        record OrderPlaced(String orderId, double amount) {}
        listeners.computeIfAbsent(OrderPlaced.class, k -> new ArrayList<>())
                .add(event -> {
                    OrderPlaced e = (OrderPlaced) event;
                    System.out.println("    [Email] Order confirmation: " + e.orderId());
                });
        listeners.computeIfAbsent(OrderPlaced.class, k -> new ArrayList<>())
                .add(event -> {
                    OrderPlaced e = (OrderPlaced) event;
                    System.out.println("    [Analytics] Tracking order: " + e.orderId() + ", $" + e.amount());
                });

        // Publish event
        OrderPlaced event = new OrderPlaced("ORD-001", 99.99);
        System.out.println("  Publishing: " + event);
        listeners.getOrDefault(event.getClass(), List.of())
                .forEach(listener -> listener.accept(event));
    }

    // ========================================================================
    // 5. TRANSACTION MANAGEMENT DEEP DIVE
    // ========================================================================
    static void transactionManagement() {
        System.out.println("\n=== 5. Transaction Management ===\n");

        System.out.println("""
              @Transactional PROPAGATION TİPLERİ:
              ┌──────────────────┬───────────────────────────────────────────┐
              │ REQUIRED (def.)  │ Varsa katıl, yoksa yeni aç               │
              │ REQUIRES_NEW     │ Her zaman yeni transaction                │
              │ NESTED           │ Savepoint ile iç içe                      │
              │ SUPPORTS         │ Varsa katıl, yoksa transaction'sız        │
              │ NOT_SUPPORTED    │ Transaction'ı askıya al                   │
              │ MANDATORY        │ Transaction yoksa exception               │
              │ NEVER            │ Transaction varsa exception               │
              └──────────────────┴───────────────────────────────────────────┘
              
              @Transactional ISOLATION LEVELS:
              ┌──────────────────┬──────┬──────────────┬───────────┐
              │ Level            │Dirty │Non-Repeatable│Phantom    │
              │                  │Read  │Read          │Read       │
              ├──────────────────┼──────┼──────────────┼───────────┤
              │ READ_UNCOMMITTED │ ✅   │ ✅           │ ✅        │
              │ READ_COMMITTED   │ ❌   │ ✅           │ ✅        │
              │ REPEATABLE_READ  │ ❌   │ ❌           │ ✅        │
              │ SERIALIZABLE     │ ❌   │ ❌           │ ❌        │
              └──────────────────┴──────┴──────────────┴───────────┘
              
              ⚠️ YAYGININ HATALAR:
              
              1. Checked exception rollback yapmaz:
                 @Transactional(rollbackFor = Exception.class) // Tüm exception'lar
              
              2. Self-invocation proxy'yi bypass eder:
                 this.otherMethod() // ❌ Proxy çalışmaz!
              
              3. Private method'da @Transactional çalışmaz:
                 → CGLIB proxy subclass oluşturur, private override edilemez
              
              4. readOnly = true performans kazandırır:
                 @Transactional(readOnly = true)
                 → Hibernate flush mode MANUAL
                 → Dirty checking kapalı
                 → Read replica'ya yönlendirme
              """);
    }

    // ========================================================================
    // 6. SPRING BOOT AUTO-CONFIGURATION
    // ========================================================================
    static void autoConfiguration() {
        System.out.println("=== 6. Spring Boot Auto-Configuration ===\n");

        System.out.println("""
              AUTO-CONFIGURATION NASIL ÇALIŞIR:
              
              1. @SpringBootApplication
                 └── @EnableAutoConfiguration
                      └── META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
              
              2. Conditional annotations ile karar:
                 @ConditionalOnClass(DataSource.class)
                 @ConditionalOnMissingBean(DataSource.class)
                 @ConditionalOnProperty(name = "spring.datasource.url")
              
              AUTO-CONFIG SIRASI:
              ┌────────────────────────────────────────────────────┐
              │ 1. Classpath taranır (hangi jar'lar var?)          │
              │ 2. Auto-configuration sınıfları yüklenir           │
              │ 3. @Conditional kontrolleri yapılır                │
              │ 4. Kullanıcının kendi @Bean'leri öncelikli         │
              │ 5. Geri kalan auto-config bean'leri register edilir│
              └────────────────────────────────────────────────────┘
              
              CUSTOM AUTO-CONFIGURATION YAZMA:
              
              @AutoConfiguration
              @ConditionalOnClass(MyLibrary.class)
              @EnableConfigurationProperties(MyProperties.class)
              public class MyAutoConfiguration {
                  
                  @Bean
                  @ConditionalOnMissingBean
                  public MyService myService(MyProperties props) {
                      return new MyService(props.getUrl());
                  }
              }
              
              // application.yml
              my:
                library:
                  url: https://api.example.com
                  timeout: 30s
              
              DEBUG:
              --debug flag → Auto-configuration raporu yazdırır
              Actuator /conditions endpoint → Hangi config aktif/pasif
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   ADVANCED SPRING FRAMEWORK                         ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        beanLifecycle();
        iocInternals();
        aopDeepDive();
        springEventSystem();
        transactionManagement();
        autoConfiguration();
    }
}

