# Section 03 — Databases, JPA & Migrations — Prompts

All Claude prompts used in this section (15 prompts), in lecture order. Each prompt is reproduced verbatim from the course scripts.

## Lecture 7 — Data Modeling with Claude: @Entity, Relationships & Hibernate Trade-offs

**Prompt 1 — Claude: explore entity design options**

```
I need to design JPA entities for the Orders API. Before generating any code,
reason through the design options for these two entities:

Order:
- id: UUID (database-generated)
- customerId: Long (reference, not a foreign key to another table in this service)
- shippingAddress: String
- status: enum (PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)
- createdAt, updatedAt: timestamps
- Has many OrderItems

OrderItem:
- id: Long (auto-increment)
- productId: Long (reference, not a foreign key)
- quantity: int
- Belongs to one Order

For each entity, answer these questions:
1. What fetch type should the relationship use, and why?
2. What cascade types are appropriate, and which ones should be avoided?
3. Should I use @Enumerated(STRING) or @Enumerated(ORDINAL) for status, and why?
4. What are the Hibernate implications of UUID vs Long for the Order ID?

Do not generate Java code yet. Just reason through the trade-offs.
```

**Prompt 2 — Claude: generate Order entity**

```
Generate the Order entity class based on the design we just discussed.

Package: com.example.orders.domain

Requirements:
- @Entity, @Table(name = "orders")
- id: UUID, generated with @GeneratedValue(strategy = GenerationType.UUID)
- customerId: Long, @Column(nullable = false)
- shippingAddress: String, @Column(nullable = false)
- status: OrderStatus enum, @Enumerated(EnumType.STRING), @Column(nullable = false)
- createdAt: LocalDateTime, @CreatedDate
- updatedAt: LocalDateTime, @LastModifiedDate
- items: List<OrderItem>, @OneToMany(mappedBy = "order",
  cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)

Also generate the OrderStatus enum in the same package.

Constraints:
- No Lombok — write getters, setters, and constructors explicitly
- Protected no-arg constructor for JPA
- Add @EntityListeners(AuditingEntityListener.class) for the timestamps
- equals/hashCode based on id only (UUID)
```

**Prompt 3 — Claude: generate OrderItem entity**

```
Generate the OrderItem entity class.

Package: com.example.orders.domain

Requirements:
- @Entity, @Table(name = "order_items")
- id: Long, @GeneratedValue(strategy = GenerationType.IDENTITY)
- order: Order, @ManyToOne(fetch = FetchType.LAZY), @JoinColumn(name = "order_id", nullable = false)
- productId: Long, @Column(nullable = false)
- quantity: int, @Column(nullable = false)

Constraints:
- No Lombok
- Protected no-arg constructor for JPA
- equals/hashCode based on id only
```

**Prompt 4 — Claude: generate repository**

```
Generate the OrderRepository interface.

Package: com.example.orders.repository

Requirements:
- Extend JpaRepository<Order, UUID>
- No custom query methods yet — just the standard CRUD operations

Constraints:
- Interface only, no @Repository annotation needed (Spring Data provides it)
- Import com.example.orders.domain.Order
```

**Prompt 5 — Claude: enable JPA auditing**

```
Generate a JpaAuditingConfig class that enables JPA auditing.

Package: com.example.orders.config

Requirements:
- @Configuration
- @EnableJpaAuditing
- Nothing else — keep it minimal
```

## Lecture 8 — Flyway Migrations: Versioned Scripts, Rollbacks & What Claude Gets Wrong

**Prompt 1 — Claude: generate migration from entities**

```
Generate a Flyway migration script for the Order and OrderItem entities we just created.

File: src/main/resources/db/migration/V1__create_orders_and_order_items.sql

Requirements:
- Read the Order and OrderItem entity classes in com.example.orders.domain
- Generate PostgreSQL DDL that exactly matches the JPA annotations
- Order table: orders
  - id: UUID primary key (use uuid type, not varchar)
  - customer_id: BIGINT NOT NULL
  - shipping_address: VARCHAR(255) NOT NULL
  - status: VARCHAR(20) NOT NULL DEFAULT 'PENDING'
  - created_at: TIMESTAMP NOT NULL DEFAULT NOW()
  - updated_at: TIMESTAMP NOT NULL DEFAULT NOW()
- OrderItem table: order_items
  - id: BIGSERIAL primary key
  - order_id: UUID NOT NULL, foreign key referencing orders(id)
  - product_id: BIGINT NOT NULL
  - quantity: INTEGER NOT NULL
- Add an index on order_items.order_id (foreign key columns need indexes in PostgreSQL)
- Add an index on orders.customer_id (we'll query by customer)
- Include a rollback comment at the top showing the DROP statements

Constraints:
- PostgreSQL syntax only
- Use snake_case for all column and table names
- Include CHECK constraint: quantity > 0
```

**Prompt 2 — Claude: enable Flyway and connect to database**

```
Update src/main/resources/application.yml to enable Flyway.

Changes needed:
- Set spring.flyway.enabled to true
- Keep all other configuration the same

Do not change anything else in the file.
```

**Prompt 3 — Claude: replace stub with real service**

```
Replace OrderServiceStub with a real OrderServiceImpl that persists orders
to the database.

Package: com.example.orders.service.impl

Requirements:
- Implement OrderService interface
- Inject OrderRepository via constructor
- createOrder method:
  - Create a new Order entity from the CreateOrderRequest DTO
  - Set status to PENDING
  - Map each CreateOrderItemRequest to an OrderItem entity
  - Set the Order reference on each OrderItem (bidirectional relationship)
  - Save the Order (cascade will persist the items)
  - Return the generated UUID
- @Transactional on the createOrder method

Constraints:
- Constructor injection only
- No Lombok
- Delete or rename OrderServiceStub — only one implementation should exist
- Import from com.example.orders.domain, com.example.orders.dto, com.example.orders.repository
```

## Lecture 9 — N+1 queries, lazy loading traps, and using Claude to audit your Hibernate usage

**Prompt 1 — add a GET endpoint for demonstration**

```
Add a GET endpoint to OrderController for retrieving orders by customer.

Method: GET /api/orders?customerId={customerId}
- Accept customerId as @RequestParam (required)
- Return List<OrderDetailResponse>

Create OrderDetailResponse as a new Java record in com.example.orders.dto:
- orderId: UUID
- customerId: Long
- shippingAddress: String
- status: String
- items: List<OrderItemResponse>

Create OrderItemResponse as a new Java record in com.example.orders.dto:
- productId: Long
- quantity: int

Add a method to OrderService interface:
  List<OrderDetailResponse> getOrdersByCustomer(Long customerId)

Implement it in OrderServiceImpl:
- Use orderRepository.findByCustomerId(customerId)
- Map each Order entity to OrderDetailResponse, including its items
- Add the findByCustomerId method to OrderRepository

Constraints:
- Constructor injection only
- No Lombok
- @Transactional(readOnly = true) on the read method
- Do NOT add @EntityGraph or JOIN FETCH yet — I want to demonstrate the N+1 problem first
```

**Prompt 2 — Claude: diagnose from SQL output**

```
I'm seeing an N+1 query problem. Here's the Hibernate SQL output from a single
GET /api/orders?customerId=1 request that returned 5 orders:

[Paste the SQL output from the console here]

1. Confirm this is an N+1 problem and explain exactly which relationship causes it
2. Show me two different fixes:
   a. Using a @EntityGraph annotation on the repository method
   b. Using a JPQL query with JOIN FETCH
3. For each fix, explain the trade-off — when would you prefer one over the other?
```

**Prompt 3 — apply the EntityGraph fix**

```
Apply the @EntityGraph fix to OrderRepository.findByCustomerId.

Update the repository method to use:
@EntityGraph(attributePaths = {"items"})
List<Order> findByCustomerId(Long customerId);

Return only the changed file.
```

**Prompt 4 — Claude: explain EXPLAIN output**

```
Here's the EXPLAIN ANALYZE output for our orders query:

[Paste the EXPLAIN ANALYZE output here]

1. Is this query using the index on customer_id we created in the migration?
2. Is the join on order_items efficient — is it using the index on order_id?
3. Are there any suggestions for improving this query's performance at scale
   (e.g. 100k+ orders)?
```

## Lecture 10 — @Transactional Boundaries & Data Integrity: When to Push Back on Claude

**Prompt 1 — Claude: demonstrate incorrect placement**

```
I have a question about @Transactional placement. Consider this scenario:

OrderServiceImpl has a createOrder method that:
1. Saves the order to the database
2. Calls a private method sendOrderConfirmation() that logs the order creation

If I put @Transactional on createOrder, does the transaction cover
sendOrderConfirmation() too?

Now consider another scenario: if createOrder calls another public method
validateInventory() on the SAME class (this), does validateInventory() get its
own transaction if it has @Transactional(propagation = REQUIRES_NEW)?

Explain how Spring's proxy-based AOP affects both scenarios.
```

**Prompt 2 — Claude: audit existing @Transactional usage**

```
Review all @Transactional annotations in the Orders API codebase and audit them.

For each method that has @Transactional, answer:
1. Is it on a public method of a Spring-managed bean? (If not, it's silently ignored)
2. Is it on the service layer, not the controller? (Architecture rule)
3. Should it be readOnly = true? (Read-only methods should declare this for
   Hibernate flush optimization)
4. Is the propagation level correct for what the method does?

List any problems you find and suggest fixes.
```

**Prompt 3 — Claude: explain readOnly optimization**

```
Explain specifically what @Transactional(readOnly = true) does at the Hibernate
level. Does it actually prevent writes? What optimization does it enable?
Keep it concise — three sentences maximum.
```
