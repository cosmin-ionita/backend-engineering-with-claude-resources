# Section 05 — Testing — Prompts

All Claude prompts used in this section (6 prompts), in lecture order. Each prompt is reproduced verbatim from the course scripts.

## Lecture 15 — Generating unit tests with JUnit 5 + Mockito: real assertions, not just verify()

**Prompt 1 — Claude: generate unit tests with constraints**

```
Generate unit tests for OrderServiceImpl using JUnit 5 + Mockito.

Class: com.example.orders.service.impl.OrderServiceImplTest
(in src/test/java)

Test the createOrder method:
1. Happy path: valid request creates an order and returns a UUID
2. Verify the Order entity passed to repository.save() has correct fields
   using ArgumentCaptor — capture the Order argument and assert:
   - customerId matches the request
   - status is PENDING
   - shippingAddress matches the request
   - items list size matches the request
   - each item has correct productId and quantity
3. Empty items list after validation — what happens if somehow an empty
   list gets through?

Test the getOrdersByCustomer method:
4. Returns mapped DTOs when orders exist
5. Returns empty list when no orders found (not null, not exception)

Test the searchByStatus method:
6. Valid status returns mapped results
7. Invalid status string throws IllegalArgumentException

Constraints:
- Use @ExtendWith(MockitoExtension.class), not @SpringBootTest
- Mock OrderRepository with @Mock
- Inject into OrderServiceImpl with @InjectMocks
- Use AssertJ assertThat() for ALL assertions — no assertEquals, no verify()-only tests
- Every test must assert on actual return values or captured arguments
- Use ArgumentCaptor<Order> to inspect what was passed to repository.save()
- Name tests: methodName_scenario_expectedResult
- Include @DisplayName on each test with a human-readable description
```

**Prompt 2 — Claude: generate edge case tests**

```
Add edge case tests to OrderServiceImplTest:

1. createOrder with a single item (minimum valid request)
2. createOrder with 100 items (large order — verify all items are mapped)
3. getOrdersByCustomer where orders have no items (empty items list on entity)

Use the same style: AssertJ assertions, @DisplayName, descriptive method names.
```

## Lecture 16 — Integration tests with @SpringBootTest + Testcontainers: real DB, real behavior

**Prompt 1 — Claude: generate Testcontainers base class**

```
Generate an abstract base class for integration tests using Testcontainers.

Class: com.example.orders.IntegrationTestBase (in src/test/java)

Requirements:
- @SpringBootTest with webEnvironment = RANDOM_PORT
- @Testcontainers annotation
- Start a PostgreSQL 16 container using @Container with a static
  PostgreSQLContainer
- Use @DynamicPropertySource to override spring.datasource.url,
  spring.datasource.username, and spring.datasource.password with
  the container's JDBC URL and credentials
- Set spring.flyway.enabled to true in the dynamic properties
- The container should be shared across all test classes (static field)

Constraints:
- No Lombok
- Use org.testcontainers.containers.PostgreSQLContainer
- Do not use @ActiveProfiles — override properties dynamically
- Add a comment explaining why the container is static (shared across tests
  for performance — starting a new container per class is slow)
```

**Prompt 2 — Claude: generate OrderService integration test**

```
Generate an integration test class for OrderServiceImpl.

Class: com.example.orders.service.impl.OrderServiceIT (in src/test/java)
Extends: IntegrationTestBase

Test the createOrder flow end-to-end:
1. Create an order via orderService.createOrder()
2. Assert the returned UUID is not null
3. Use orderRepository.findById() to load the order from the database
4. Assert the loaded order has:
   - correct customerId
   - status PENDING
   - correct shippingAddress
   - correct number of items
   - each item has correct productId and quantity

Test the getOrdersByCustomer flow:
5. Create two orders for the same customer
6. Call getOrdersByCustomer
7. Assert the result has exactly 2 entries with correct data

Test data isolation:
8. Create orders for two different customers
9. Assert getOrdersByCustomer returns only the correct customer's orders

Constraints:
- Inject OrderService and OrderRepository with @Autowired (acceptable in tests)
- Use @Transactional on the test class for automatic rollback after each test
- Use AssertJ assertThat() for all assertions
- Name tests: methodName_scenario_expectedResult
- Include @DisplayName on each test
- Build test data using helper methods — do not repeat CreateOrderRequest
  construction in every test
```

## Lecture 17 — Making Claude write the test first, then the implementation (TDD with AI)

**Prompt 1 — describe the feature**

```
I want to add an order cancellation feature. Here are the business rules:

- An order can only be cancelled if its current status is PENDING or CONFIRMED
- An order with status SHIPPED or DELIVERED cannot be cancelled
- Cancelling an already cancelled order should return 422

Do NOT write the implementation yet. Write the test first.

Generate an integration test class:
com.example.orders.service.impl.OrderCancellationIT
Extends: IntegrationTestBase

Test cases:
1. Cancel a PENDING order — succeeds, status becomes CANCELLED
2. Cancel a CONFIRMED order — succeeds, status becomes CANCELLED
3. Cancel a SHIPPED order — throws IllegalArgumentException
4. Cancel a DELIVERED order — throws IllegalArgumentException
5. Cancel an already CANCELLED order — throws IllegalArgumentException

Constraints:
- Use AssertJ assertThat() and assertThatThrownBy()
- Create orders via the existing createOrder() method, then directly
  update their status in the repository to set up the precondition
- The cancellation method signature should be:
  void cancelOrder(UUID orderId) on OrderService
- @DisplayName on each test
- Tests WILL NOT COMPILE yet — that's expected. The method doesn't exist.
```

**Prompt 2 — Claude: implement to pass the tests**

```
Now implement the cancelOrder feature — just enough to make all five tests
in OrderCancellationIT pass.

Requirements:
- Add cancelOrder(UUID orderId) to OrderService interface
- Implement it in OrderServiceImpl:
  - Load the order by ID (throw IllegalArgumentException if not found)
  - Check the current status
  - If PENDING or CONFIRMED: set status to CANCELLED, save
  - If SHIPPED, DELIVERED, or CANCELLED: throw IllegalArgumentException
    with a descriptive message
- @Transactional on the implementation method

Do not add a controller endpoint yet — just the service layer.

Constraints:
- No Lombok
- Constructor injection
- The implementation must make all five tests pass — do not change the tests
```
