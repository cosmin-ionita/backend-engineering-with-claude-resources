# orders-api — Claude Context

## Project
Spring Boot 3 REST API for order management.
Java 21, Maven, PostgreSQL, Flyway migrations.

## Package Structure
Root package: com.example.orders
- controller/    — @RestController classes only, no business logic
- service/       — interfaces + impl/ subdirectory for implementations
- repository/    — Spring Data JPA repositories
- domain/        — @Entity classes and value objects
- dto/           — request/response DTOs (no JPA annotations on DTOs)
- config/        — Spring configuration classes
- exception/     — custom exceptions and @RestControllerAdvice

## Coding Rules
- Constructor injection only — never @Autowired on fields
- No Lombok — use plain Java records for DTOs, regular classes for entities
- Services must be defined as interfaces; implementations go in service/impl/
- Error responses use Spring Boot 3 ProblemDetail (RFC 7807) — no custom wrappers
- All controller endpoints must have explicit @Operation annotations (springdoc)

## Database
- PostgreSQL only — no H2, not even for tests
- Flyway for all schema changes — never use spring.jpa.hibernate.ddl-auto=create
- Migration files: src/main/resources/db/migration/V{n}__{description}.sql
- Always include a rollback comment at the top of each migration

## JPA Rules
- FetchType.LAZY on all @ManyToOne and @OneToMany by default
- Never cascade DELETE without an explicit comment explaining why
- @Transactional belongs on the service implementation, not the controller

## Testing
- JUnit 5 + Mockito + AssertJ — no JUnit 4
- Use Testcontainers for any test touching the database — never mock the DB layer
- Integration test classes end in IT (e.g. OrderServiceIT)
- Unit test classes end in Test (e.g. OrderServiceTest)
- Prefer AssertJ assertThat() over JUnit assertEquals()

## Security
- Spring Security 6 with JWT authentication — stateless sessions, no cookies
- JWT tokens signed with HMAC-SHA256 using the secret from application.yml
- Access tokens expire in 15 minutes; refresh tokens expire in 7 days
- All endpoints require authentication except: /api/auth/**, /swagger-ui/**, /api-docs/**, /actuator/health
- Return 401 with ProblemDetail on invalid/expired token
- Security classes go in the security/ package
- Never store plaintext passwords — use BCryptPasswordEncoder

## Async & Events
- @Async methods must return void or CompletableFuture — never a raw value
- @Async methods must be on a separate bean (not self-invoked) — Spring proxy requirement
- Use ApplicationEventPublisher for decoupled event-driven flows
- Event listeners annotated with @EventListener or @TransactionalEventListener
- @TransactionalEventListener(phase = AFTER_COMMIT) for events that depend on committed data
- Spring Retry (@Retryable) for transient failure handling in async methods
- Custom thread pool configuration via TaskExecutor beans — never use the default SimpleAsyncTaskExecutor

## Observability
- Structured logging with logstash-logback-encoder — use LogstashEncoder for JSON output in production profile
- MDC (Mapped Diagnostic Context) for correlation IDs — add a servlet filter that sets/clears correlation ID per request
- Custom Micrometer metrics for business observability: counters for order events, timers for service methods
- Actuator endpoints already configured: health, info, metrics, prometheus
- Log levels: ERROR for failures, WARN for degraded states, INFO for business events, DEBUG for diagnostics
- Never log sensitive data (passwords, tokens, PII)
- Always clear MDC in a finally block — MDC leaks across pooled threads are a production bug

## What NOT to Do
- No field injection (@Autowired on fields)
- No @Data or @Builder from Lombok
- No spring.jpa.hibernate.ddl-auto=create or update in any profile
- No hardcoded credentials anywhere in the codebase
