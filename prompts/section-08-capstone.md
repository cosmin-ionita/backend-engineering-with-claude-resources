# Section 08 — Capstone — Prompts

All Claude prompts used in this section (8 prompts), in lecture order. Each prompt is reproduced verbatim from the course scripts.

## Lecture 22 — Architecture session: designing the orders API with Claude before touching code

**Prompt 1 — Claude: architecture design conversation**

```
I want to add order fulfillment tracking to this Orders API. Before we write
any code, let's design the feature together.

Current state:
- Order entity with status: PENDING, CONFIRMED, CANCELLED
- OrderItem entity with productId, quantity, unitPrice
- OrderService with: createOrder, getOrdersByCustomer, searchByStatus, cancelOrder
- JWT authentication, async event listeners, Spring Retry

New feature — order fulfillment:
- An order can be fulfilled (status PENDING → SHIPPED)
- Fulfillment records a tracking number and carrier name
- Only authenticated users can fulfill orders
- Fulfilling an order publishes an async event for notification

Design questions I want you to address:
1. Should fulfillment data live on the Order entity or in a separate
   Fulfillment entity? Explain the trade-offs.
2. What new endpoint(s) do we need? What are the request/response shapes?
3. Do we need a new Flyway migration? What does it add?
4. What status transitions are valid? What happens if someone tries to
   fulfill a CANCELLED order?
5. What should the async event contain?
6. What integration test scenarios should we cover?

Do NOT generate any code. Just the design — I want to agree on the approach
before we build.
```

**Prompt 2 — Claude: finalize the spec**

```
Good. Let's go with the approach of adding fulfillment fields directly to the
Order entity — trackingNumber and carrierName as nullable columns. A separate
Fulfillment entity is over-engineering for this use case.

Summarize the final design as a concise spec I can reference during the build:
- Entity changes
- New migration
- New endpoint (method, path, request body, response, status codes)
- Status transition rules
- Async event
- Test scenarios (unit + integration)

Keep it under 30 lines. This is our implementation checklist.
```

## Lecture 23 — Capstone Build: REST API, JPA, Flyway, Spring Security & Testcontainers

**Prompt 1 — Claude: generate Flyway migration**

```
Generate a Flyway migration to add fulfillment tracking to the orders table.

File: src/main/resources/db/migration/V2__add_fulfillment_fields.sql

Add these columns to the orders table:
- tracking_number VARCHAR(100) NULL
- carrier_name VARCHAR(100) NULL
- fulfilled_at TIMESTAMP NULL

Include a rollback comment at the top of the migration.
Do not modify any existing columns.
```

**Prompt 2 — Claude: update Order entity**

```
Update the Order entity to include the fulfillment fields that match the
V2 migration.

Add to com.example.orders.domain.Order:
- trackingNumber: String (nullable)
- carrierName: String (nullable)
- fulfilledAt: LocalDateTime (nullable)

Add a fulfill() method on the entity that:
- Sets the status to a new SHIPPED enum value
- Sets trackingNumber, carrierName, and fulfilledAt (to LocalDateTime.now())
- Throws IllegalStateException if the current status is not PENDING

Also add SHIPPED to the OrderStatus enum.

Constraints:
- No Lombok
- Use @Column(name = "...") to match the migration column names exactly
- The fulfill() method encapsulates the state transition — callers should
  not set these fields individually
```

**Prompt 3 — Claude: generate fulfillment DTO and event**

```
Generate two classes:

1. FulfillOrderRequest record in com.example.orders.dto:
   - trackingNumber: @NotBlank String
   - carrierName: @NotBlank String

2. OrderFulfilledEvent record in com.example.orders.domain:
   - orderId: UUID
   - customerId: Long
   - trackingNumber: String
   - carrierName: String

Constraints:
- Java records, not classes
- No Lombok
- Use jakarta.validation.constraints for validation annotations
```

**Prompt 4 — Claude: add fulfillOrder to service**

```
Add a fulfillOrder method to OrderService and OrderServiceImpl.

OrderService interface:
- void fulfillOrder(UUID orderId, String trackingNumber, String carrierName)

OrderServiceImpl:
- @Transactional
- Load the order by ID (throw OrderNotFoundException if missing)
- Call order.fulfill(trackingNumber, carrierName)
- Save the order
- Publish an OrderFulfilledEvent via ApplicationEventPublisher
- Increment a Micrometer counter: "orders.fulfilled" tagged with
  carrier=carrierName

Constraints:
- Constructor injection for any new dependencies
- The IllegalStateException from order.fulfill() should propagate — the
  controller will handle it
- Do not catch the exception in the service
```

**Prompt 5 — Claude: add controller endpoint**

```
Add a fulfillment endpoint to OrderController.

Endpoint: POST /api/orders/{id}/fulfill
- @Valid @RequestBody FulfillOrderRequest
- Calls orderService.fulfillOrder()
- Returns 200 with a message: "Order fulfilled successfully"
- @Operation annotation for SpringDoc

Also add a handler in GlobalExceptionHandler for IllegalStateException:
- Return 409 Conflict with ProblemDetail
- Message: the exception's message (e.g., "Order cannot be fulfilled from
  status CANCELLED")

Constraints:
- The endpoint must require authentication (it already does via SecurityConfig)
- Use ResponseEntity, not @ResponseStatus
```

**Prompt 6 — Claude: generate integration test**

```
Generate an integration test for the fulfillment feature.

Class: OrderFulfillmentIT in com.example.orders.service.impl
Extends: IntegrationTestBase

Test scenarios:
1. fulfillOrder_pendingOrder_setsStatusToShippedAndRecordsFulfillment
   - Create an order, fulfill it, verify status is SHIPPED and tracking
     fields are set
2. fulfillOrder_cancelledOrder_throwsIllegalStateException
   - Create an order, cancel it, then try to fulfill — expect
     IllegalStateException
3. fulfillOrder_nonExistentOrder_throwsOrderNotFoundException
   - Fulfill a random UUID — expect OrderNotFoundException
4. fulfillOrder_alreadyShippedOrder_throwsIllegalStateException
   - Create, fulfill, then try to fulfill again — expect
     IllegalStateException

Constraints:
- Use Testcontainers via IntegrationTestBase (already configured)
- @Transactional on the test class for rollback
- AssertJ assertThat() for all assertions — no verify()-only tests
- assertThatThrownBy() for exception scenarios
- Each test must assert on actual database state, not just method calls
```
