# Section 07 — Observability — Prompts

All Claude prompts used in this section (6 prompts), in lecture order. Each prompt is reproduced verbatim from the course scripts.

## Lecture 20 — Structured logging with Logback + MDC, and Micrometer metrics via Actuator

**Prompt 1 — Claude: generate Logback JSON config**

```
Generate a Logback configuration for structured JSON logging.

File: src/main/resources/logback-spring.xml

Requirements:
- Use Spring profiles to switch between formats:
  - "dev" profile: plain-text console output with pattern
    "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
  - Default (production): JSON output using LogstashEncoder from
    logstash-logback-encoder
- JSON output must include: timestamp, level, logger_name, message,
  thread_name, and all MDC fields automatically
- Include stack traces in a "stack_trace" field for exceptions
- Root log level: INFO
- com.example.orders: DEBUG
- org.hibernate.SQL: INFO

Constraints:
- Use <springProfile> tags for profile switching — not separate files
- Do not use JsonLayout from Logback — use LogstashEncoder specifically
- Include a comment explaining why JSON logging matters for production
```

**Prompt 2 — Claude: generate MDC correlation ID filter**

```
Generate a servlet filter that adds a correlation ID to MDC for every request.

Package: com.example.orders.config
Class: CorrelationIdFilter

Requirements:
- Implement jakarta.servlet.Filter
- Check for an incoming X-Correlation-ID header
- If present, use that value; if not, generate a UUID
- Put the correlation ID into MDC with key "correlationId"
- Also add it to the response as X-Correlation-ID header
- CRITICAL: clear MDC in a finally block after the filter chain completes
- Register as a Spring @Component with @Order(Ordered.HIGHEST_PRECEDENCE)
  so it runs before other filters

Constraints:
- No Lombok
- Use SLF4J MDC (org.slf4j.MDC), not Log4j MDC
- The finally block must call MDC.clear() — not MDC.remove("correlationId")
  — because other filters might add MDC entries that also need cleanup
```

**Prompt 3 — Claude: add custom Micrometer metrics**

```
Add custom Micrometer metrics to OrderServiceImpl.

Requirements:
- Inject MeterRegistry via constructor
- Add a Counter that increments on every order created:
  - Name: "orders.created"
  - Tag: "status" with the order's status value (e.g., "PENDING")
- Add a Timer that measures order creation duration:
  - Name: "orders.creation.duration"
  - Wrap the existing createOrder logic with Timer.record()
- Add a Gauge that tracks the count of orders with status PENDING:
  - Name: "orders.pending.count"
  - Register in the constructor using a lambda that calls the repository

Constraints:
- Do not create a separate metrics class — add directly to OrderServiceImpl
- Use MeterRegistry methods (counter(), timer(), gauge()), not the
  @Timed annotation
- Every metric must have at least one tag — untagged metrics are
  unusable in Grafana/Prometheus dashboards
```

## Lecture 21 — Incident debugging: pasting stack traces and Hibernate SQL logs into Claude

**Prompt 1 — Claude: diagnose LazyInitializationException**

```
I'm getting this error in production. Diagnose the root cause and give me the
correct fix.

Stack trace:
org.hibernate.LazyInitializationException: failed to lazily initialize a
collection of role: com.example.orders.domain.Order.items: could not
initialize proxy - no Session
    at org.hibernate.collection.spi.AbstractPersistentCollection.throwLazyInitializationException(AbstractPersistentCollection.java:635)
    at org.hibernate.collection.spi.AbstractPersistentCollection.withTemporarySessionIfNeeded(AbstractPersistentCollection.java:218)
    at org.hibernate.collection.spi.AbstractPersistentCollection.initialize(AbstractPersistentCollection.java:615)
    at org.hibernate.collection.spi.AbstractPersistentCollection.read(AbstractPersistentCollection.java:136)
    at org.hibernate.collection.spi.PersistentBag.iterator(PersistentBag.java:346)
    at com.example.orders.controller.OrderController.getOrderDetail(OrderController.java:45)

Here is the relevant code:

OrderController.java:
@GetMapping("/{id}")
public OrderDetailResponse getOrderDetail(@PathVariable UUID id) {
    Order order = orderService.findById(id);
    return OrderDetailResponse.from(order); // accesses order.getItems()
}

OrderServiceImpl.java:
public Order findById(UUID id) {
    return orderRepository.findById(id)
        .orElseThrow(() -> new OrderNotFoundException(id));
}

Order.java:
@OneToMany(mappedBy = "order", cascade = {CascadeType.PERSIST, CascadeType.MERGE},
           fetch = FetchType.LAZY)
private List<OrderItem> items = new ArrayList<>();

The service method does NOT have @Transactional.

What is the root cause and what is the correct fix? Do not suggest changing
FetchType to EAGER.
```

**Prompt 2 — Claude: diagnose slow query from SQL logs**

```
This endpoint is slow in production. Here are the Hibernate SQL logs with timing.
What's the performance issue and how do I fix it?

Endpoint: GET /api/orders?status=PENDING (returns ~50 orders)

SQL logs:
Hibernate: select o1_0.id,o1_0.customer_id,o1_0.status,o1_0.shipping_address,
  o1_0.created_at,o1_0.updated_at from orders o1_0 where o1_0.status=? [2ms]
Hibernate: select i1_0.order_id,i1_0.id,i1_0.product_id,i1_0.quantity,i1_0.unit_price
  from order_items i1_0 where i1_0.order_id=? [1ms]
Hibernate: select i1_0.order_id,i1_0.id,i1_0.product_id,i1_0.quantity,i1_0.unit_price
  from order_items i1_0 where i1_0.order_id=? [1ms]
... (48 more identical queries, one per order)

Total endpoint time: 340ms

Here is the code:

OrderRepository.java:
List<Order> findByStatus(OrderStatus status);

OrderServiceImpl.java:
@Transactional(readOnly = true)
public List<OrderDetailResponse> searchByStatus(OrderStatus status) {
    return orderRepository.findByStatus(status).stream()
        .map(OrderDetailResponse::from)  // from() accesses order.getItems()
        .toList();
}

What is causing the 50 extra queries, and what is the correct fix?
```

**Prompt 3 — Claude: diagnose deadlock**

```
We're seeing intermittent deadlocks in production under load. This error appears
roughly once per day during peak traffic.

PostgreSQL error:
ERROR: deadlock detected
DETAIL: Process 4521 waits for ShareLock on transaction 89234; blocked by process 4522.
Process 4522 waits for ShareLock on transaction 89233; blocked by process 4521.
HINT: See server log for query details.

Context: two concurrent requests are cancelling different orders that belong to the
same customer. The cancellation method updates the order status and also updates a
customer_order_count on a shared customer_stats row.

Here is the service code:

@Transactional
public void cancelOrder(UUID orderId) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new OrderNotFoundException(orderId));
    order.setStatus(OrderStatus.CANCELLED);
    orderRepository.save(order);

    // Update customer stats — this row is shared across all customer orders
    CustomerStats stats = statsRepository.findByCustomerId(order.getCustomerId());
    stats.decrementOrderCount();
    statsRepository.save(stats);
}

Two concurrent calls: cancelOrder(orderA) and cancelOrder(orderB), both for the
same customer. What causes the deadlock, and what is the prevention strategy —
not just a retry workaround?
```
