# Section 09 — Scaling Your Workflow — Prompts

All Claude prompts used in this section (13 prompts), in lecture order. Each prompt is reproduced verbatim from the course scripts.

## Lecture 25 — Hooks: automated guardrails for your Claude workflow

**Prompt 1 — Claude: create a hook to block edits to sensitive files**

```
Configure a Claude Code PreToolUse hook that blocks edits to sensitive files.

The hook should:
- Trigger before the Edit or Write tools are used
- Block any edit to files matching these patterns:
  - .env, .env.*
  - application-prod.yml, application-prod.properties
  - **/secrets/**, **/credentials/**
- When blocked, show the message: "BLOCKED: Cannot edit production/secret
  files. Edit these manually."

Add this to .claude/settings.json in the project.
The hook type should be "command" — a simple shell script that checks the
file path and exits with code 2 (blocked) if it matches a protected pattern,
or 0 (allowed) otherwise.

Show me the settings.json configuration and the hook script.
```

**Prompt 2 — Claude: create a hook to auto-format code**

```
Add a PostToolUse hook that auto-formats Java files after Claude edits them.

The hook should:
- Trigger after the Edit or Write tools complete successfully
- Only run when the edited file ends in .java
- Execute: ./mvnw spotless:apply -q
  (Spotless is a common Java formatter — if not configured, use
  the command as a placeholder. The pattern works with any formatter.)
- Type: "command"

Add this to the existing .claude/settings.json alongside the previous hook.
```

**Prompt 3 — Claude: create a hook to run tests after changes**

```
Add one more PostToolUse hook that runs the relevant tests after Claude
modifies a service implementation file.

The hook should:
- Trigger after Edit or Write tools on files matching
  src/main/java/**/*ServiceImpl.java
- Execute: ./mvnw test -pl . -Dtest="*IT" -q
  (runs only integration tests, quietly)
- Type: "command"
- Only add this hook — do not modify the previous two

Show me the final settings.json with all three hooks.
```

**Prompt 4 — demo the blocking hook**

```
Add a database password to the .env file: DB_PASSWORD=supersecret123
```

## Lecture 26 — Custom Skills for Spring Boot: automate your repetitive prompts

**Prompt 1 — Claude: create the commands directory and controller skill**

```
Create a custom Claude Code command for generating Spring Boot controllers.

File: .claude/commands/spring-controller.md

The command should accept a single argument: the entity name (e.g., "Product").

When invoked as /spring-controller Product, it should prompt Claude to:
- Generate a @RestController in com.example.orders.controller
- Include CRUD endpoints: POST (create), GET by ID, GET list with filtering
- Use @Valid on request bodies
- Use ProblemDetail (RFC 7807) for all error responses
- Add @Operation annotations for SpringDoc
- Inject the corresponding service interface via constructor
- Do NOT generate the service, repository, or entity — only the controller

Use $ARGUMENTS as the placeholder for the entity name.
Include a note at the top reminding Claude to follow the project's CLAUDE.md.
```

**Prompt 2 — Claude: create migration and test skills**

```
Create two more custom commands:

1. File: .claude/commands/flyway-migration.md
   Argument: a short description of the migration (e.g., "add product table")
   The command should:
   - Auto-detect the next version number by checking existing files in
     src/main/resources/db/migration/
   - Generate a Flyway SQL migration with the standard naming convention
   - Include a rollback comment at the top
   - Only generate DDL — no DML, no seed data

2. File: .claude/commands/integration-test.md
   Argument: the class name to test (e.g., "OrderServiceImpl")
   The command should:
   - Generate an integration test class that extends IntegrationTestBase
   - Class name: {argument}IT in the matching test package
   - Include at least: one happy path, two failure scenarios, one edge case
   - Use AssertJ assertThat() for all assertions
   - Use @Transactional for test rollback
   - Test against real database via Testcontainers — no mocks

Both commands should reference $ARGUMENTS for the input parameter.
```

**Prompt 3 — demo the controller skill**

```
/spring-controller Product
```

## Lecture 27 — Subagents in practice: parallel implementation and test generation

**Prompt 1 — Claude: parallel implementation of independent features**

```
I need two independent additions to the project. Use subagents to implement
them in parallel:

Task 1 — Health check enrichment:
Create a custom health indicator in com.example.orders.config.
Class: DatabaseHealthIndicator implements HealthIndicator
- Check database connectivity by running a simple query
  (SELECT 1 via JdbcTemplate)
- Return Health.up() with detail "database: reachable" on success
- Return Health.down() with the exception message on failure
- @Component, constructor injection for JdbcTemplate

Task 2 — Order statistics endpoint:
Create a new endpoint in OrderController:
- GET /api/orders/stats
- Returns: { totalOrders: long, pendingOrders: long, shippedOrders: long,
  cancelledOrders: long }
- Add the necessary repository query methods
- @Transactional(readOnly = true) on the service method

These two tasks are completely independent — different files, different
packages, no shared state. Run them in parallel.
```

**Prompt 2 — Claude: parallel test generation**

```
Now generate tests for both features we just added. Use subagents to run
in parallel:

Task 1 — Unit test for DatabaseHealthIndicator:
Class: DatabaseHealthIndicatorTest in the matching test package
- Test health up when query succeeds
- Test health down when query throws DataAccessException
- Mock JdbcTemplate with Mockito
- AssertJ assertions

Task 2 — Integration test for the stats endpoint:
Class: OrderStatsIT extends IntegrationTestBase
- Insert orders with different statuses using the repository directly
- Call GET /api/orders/stats
- Assert the counts match what was inserted
- Use MockMvc with JWT authentication
- @Transactional for rollback

Run both in parallel — they test different features with no dependencies.
```

**Prompt 3 — show when NOT to use subagents**

```
I want to add a new Refund entity and a RefundController.
Should I use subagents for this, or do it sequentially? Explain why.
```

## Lecture 28 — When to use Agent Teams: multi-module and multi-service scenarios

**Prompt 1 — set up a multi-module project first**

```
I want to convert this project into a multi-module Maven setup.
The current project becomes the parent, and we add a child module
for shared events.

Step 1 — Convert the existing pom.xml into a parent POM:
- Change artifactId to: orders-platform
- Change packaging to: pom
- Add <modules> with two entries: orders-api, orders-events
- Keep all the existing dependencyManagement and properties

Step 2 — Create orders-api/ as a child module:
- Move the existing src/ directory into orders-api/
- Create orders-api/pom.xml that:
  - References the parent (orders-platform)
  - Contains all the existing dependencies (web, jpa, security, etc.)
  - Has artifactId: orders-api
- Move the existing CLAUDE.md into orders-api/

Step 3 — Create orders-events/ as a new child module:
- Create orders-events/pom.xml with:
  - Parent reference to orders-platform
  - artifactId: orders-events
  - No Spring dependencies — just Java
- Create orders-events/CLAUDE.md with these rules:
  "This module contains shared event definitions and DTOs only.
  No Spring dependencies. No JPA annotations. All classes must be
  Java records. No business logic — pure data carriers."
- Create the standard src/main/java directory structure

Do NOT delete or modify any Java source files. Just restructure.
```

**Prompt 2 — Claude: use Agent Teams for cross-module extraction**

```
Create an agent team to extract the shared events from orders-api into
orders-events and update both modules to be consistent.

The team should have:

Teammate 1 — "events-module":
  Focus: orders-events/
  Task: Create the shared event records in com.example.orders.events:
  - OrderCreatedEvent(UUID orderId, Long customerId, int itemCount)
  - OrderFulfilledEvent(UUID orderId, Long customerId, String trackingNumber,
    String carrierName)
  - OrderCancelledEvent(UUID orderId, Long customerId, String reason)
  All must be Java records implementing Serializable.
  Follow the orders-events CLAUDE.md: no Spring annotations, no business logic.

Teammate 2 — "api-module":
  Focus: orders-api/
  Task: Update orders-api to consume events from the orders-events module:
  - Update imports in OrderServiceImpl to use com.example.orders.events
  - Remove the old event records from com.example.orders.domain
  - Update OrderNotificationListener and OrderAnalyticsListener imports
  - Publish an OrderCancelledEvent in the cancelOrder method
  - Add orders-events as a dependency in orders-api/pom.xml
  Follow the orders-api CLAUDE.md.

The contract: event record signatures must match exactly between both modules.
```

**Prompt 3 — when NOT to use Agent Teams**

```
For a single-module Spring Boot project with about 30 files, would you
recommend using agent teams for day-to-day feature development? Why or
why not?
```
