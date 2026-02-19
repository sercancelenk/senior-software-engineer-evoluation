package com.bootcamp.springboot;

/**
 * ============================================================================
 * SPRING BOOT ESSENTIALS - Senior Developer Bootcamp
 * ============================================================================
 *
 * Spring Boot ile senior düzey bilgi gerektiren konular:
 *
 * 1. DEPENDENCY INJECTION   - Constructor injection, @Qualifier, @Primary
 * 2. BEAN LIFECYCLE          - @PostConstruct, @PreDestroy, InitializingBean
 * 3. PROFILES & CONFIG       - @Profile, @ConfigurationProperties, externalized config
 * 4. AOP (Aspect Oriented)   - Cross-cutting concerns (logging, security, caching)
 * 5. EXCEPTION HANDLING      - @ControllerAdvice, @ExceptionHandler, Problem Details
 * 6. VALIDATION              - Bean Validation, Custom Validators
 * 7. REST BEST PRACTICES     - Proper status codes, HATEOAS, pagination
 * 8. ACTUATOR                - Health checks, metrics, custom endpoints
 * 9. EVENT SYSTEM            - ApplicationEvent, @EventListener, @TransactionalEventListener
 * 10. CUSTOM AUTO-CONFIG     - META-INF/spring.factories, @Conditional
 *
 * Bu dosya referans dökümantasyonu niteliğindedir.
 * Spring Boot'un çalışması için ayrı bir modül/profil gerektirir.
 * ============================================================================
 */

// ============================================================================
// 1. PROPER LAYERED ARCHITECTURE
// ============================================================================
/*

┌─────────────────────────────────────────────────────────┐
│                     Controller Layer                      │
│  @RestController, @RequestMapping                        │
│  HTTP Request/Response, Validation, Status Codes         │
├──────────────────────────────────────────────────────────┤
│                     Service Layer                         │
│  @Service, @Transactional                                │
│  Business Logic, Orchestration                           │
├──────────────────────────────────────────────────────────┤
│                     Repository Layer                      │
│  @Repository, JpaRepository                              │
│  Data Access, Queries                                    │
├──────────────────────────────────────────────────────────┤
│                     Domain/Entity Layer                    │
│  @Entity, Value Objects, Domain Events                   │
└──────────────────────────────────────────────────────────┘

*/

public class SpringBootShowcase {

    /**
     * Bu dosyadaki kod örnekleri Spring IoC container'ı olmadan compile edilebilir
     * şekilde tasarlanmıştır. Gerçek Spring Boot uygulaması için aşağıdaki alt
     * package'lardaki dosyalara bakınız.
     */
    public static void main(String[] args) {
        System.out.println("=== Spring Boot Essentials ===");
        System.out.println("""
                
                Spring Boot Senior Developer Checklist:
                
                ✅ 1. Constructor Injection (field injection KULLANMA!)
                   @Service
                   class UserService {
                       private final UserRepository repo;  // final!
                       UserService(UserRepository repo) { this.repo = repo; }
                   }
                
                ✅ 2. Profiles & Configuration
                   @ConfigurationProperties(prefix = "app")
                   record AppProperties(String name, int maxRetries, Duration timeout) {}
                
                ✅ 3. Global Exception Handling
                   @ControllerAdvice
                   class GlobalExceptionHandler {
                       @ExceptionHandler(NotFoundException.class)
                       ProblemDetail handleNotFound(NotFoundException ex) {
                           return ProblemDetail.forStatusAndDetail(NOT_FOUND, ex.getMessage());
                       }
                   }
                
                ✅ 4. Validation
                   record CreateUserRequest(
                       @NotBlank String name,
                       @Email String email,
                       @Min(18) int age
                   ) {}
                
                ✅ 5. Transactional Management
                   @Transactional(readOnly = true)     // Okuma işlemleri
                   @Transactional(propagation = REQUIRES_NEW) // Bağımsız transaction
                   @Transactional(rollbackFor = Exception.class)  // Checked exception'da rollback
                
                ✅ 6. AOP - Cross-cutting Concerns
                   @Aspect @Component
                   class LoggingAspect {
                       @Around("@annotation(Loggable)")
                       Object log(ProceedingJoinPoint pjp) {
                           // Before
                           Object result = pjp.proceed();
                           // After
                           return result;
                       }
                   }
                
                ✅ 7. Event-Driven Architecture
                   record OrderCreatedEvent(String orderId) {}
                   
                   // Publisher
                   applicationEventPublisher.publishEvent(new OrderCreatedEvent("ORD-1"));
                   
                   // Listener
                   @TransactionalEventListener(phase = AFTER_COMMIT)
                   void onOrderCreated(OrderCreatedEvent event) { ... }
                
                ✅ 8. Actuator & Health Checks
                   @Component
                   class DatabaseHealthIndicator implements HealthIndicator {
                       public Health health() {
                           return Health.up().withDetail("db", "connected").build();
                       }
                   }
                
                ✅ 9. Caching
                   @Cacheable(value = "users", key = "#userId")
                   @CacheEvict(value = "users", key = "#userId")
                   @CachePut(value = "users", key = "#result.id")
                
                ✅ 10. Testing
                   @SpringBootTest                    // Full context
                   @WebMvcTest(UserController.class)  // Controller only
                   @DataJpaTest                       // JPA only
                   @MockBean / @SpyBean              // Mock dependencies
                
                ✅ 11. Security Best Practices
                   - CORS configuration
                   - CSRF protection
                   - JWT token validation
                   - Method-level security: @PreAuthorize("hasRole('ADMIN')")
                
                ✅ 12. Performance
                   - Connection pooling (HikariCP)
                   - Lazy loading vs Eager loading (N+1 problem!)
                   - @Async for non-blocking operations
                   - Response compression
                """);
    }
}

