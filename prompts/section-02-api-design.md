# Section 02 — API Design — Prompts

All Claude prompts used in this section (9 prompts), in lecture order. Each prompt is reproduced verbatim from the course scripts.

## Lecture 4 — Designing REST APIs with Claude: contracts before code

**Prompt 1 — Claude: resource and endpoint design**

```
We're building a backend REST API for order management. Before writing any code,
I want to use you as a design partner.

Here's the domain:
- Customers place orders containing one or more items (productId + quantity)
- Orders have a status lifecycle: PENDING → CONFIRMED → SHIPPED → DELIVERED
  (or CANCELLED at any point before SHIPPED)
- Orders have a shipping address
- This is the first version — keep the scope narrow

Design the REST resource structure and endpoints for this API.
For each endpoint specify:
- HTTP method and path
- Brief description of intent
- Request body shape (if applicable)
- Success status code
- Possible error status codes

Do not generate any Java code. Return only the API contract as a table or list.
```

**Prompt 2 — Claude: error envelope design**

```
Good. Two refinements:

1. Distinguish 400 (malformed input / validation failure) from
   422 (valid input that violates a business rule, e.g. cancelling a shipped order).
   Update the endpoint list to reflect this.

2. Define the error response envelope we'll use consistently across all endpoints.
   Requirements:
   - Use RFC 7807 Problem Details format (Spring Boot 3 supports this natively
     via ProblemDetail)
   - For 400 validation errors: include a field-level breakdown of what failed
   - For 422 business errors: include a machine-readable error code string

   Show me the JSON shape for both cases — no Java code yet.
```

## Lecture 5 — Controllers, @Valid & @ExceptionHandler: Consistent Error Responses

**Prompt 1 — Claude: generate DTOs**

```
Generate the request and response DTOs for the POST /api/orders endpoint.

Specifications:
- Use Java records (no classes, no Lombok)
- Package: com.example.orders.dto

CreateOrderRequest record:

  - customerId: Long — @NotNull, message "customerId is required"
  - items: List<CreateOrderItemRequest> — @NotEmpty + @Valid (both annotations required
    to trigger nested validation)
  - shippingAddress: String — @NotBlank, message "shippingAddress is required"

CreateOrderItemRequest record:
  - productId: Long — @NotNull, message "productId is required"
  - quantity: int — @Min(1), message "quantity must be at least 1"

OrderResponse record:
  - orderId: UUID

Generate all three records. Use jakarta.validation.constraints, not javax.
```

**Prompt 2 — Claude: generate service interface**

```
Generate the OrderService interface only — no implementation yet.

Package: com.example.orders.service

Method:
  UUID createOrder(CreateOrderRequest request)

Constraints:
- Interface only, no @Service annotation
- Import com.example.orders.dto.CreateOrderRequest
- No Javadoc needed
```

**Prompt 3 — Claude: generate controller**

```
Generate the OrderController for POST /api/orders.

Package: com.example.orders.controller

Requirements:
- @RestController, @RequestMapping("/api/orders")
- Inject OrderService via constructor — no field injection
- POST handler: accepts @Valid @RequestBody CreateOrderRequest, returns ResponseEntity<OrderResponse>
- Success: HTTP 201 with OrderResponse body
- On validation failure Spring will throw MethodArgumentNotValidException —
  that is handled globally, do not catch it here
- No @Operation or @ApiResponse annotations yet — those come in the next lecture

Constraints:
- Constructor injection only
- No Lombok
- Import from com.example.orders.dto and com.example.orders.service
```

**Prompt 4 — Claude: generate exception handler**

```
Generate a GlobalExceptionHandler using @RestControllerAdvice.

Package: com.example.orders.exception

Handle two cases:

1. MethodArgumentNotValidException → HTTP 400
   Use Spring Boot 3 ProblemDetail (not a custom error class).
   Set title to "Validation Error".
   Add a property "errors" containing a Map<String, String> of field name → message.
   Extract field errors from ex.getBindingResult().getFieldErrors().

2. IllegalArgumentException → HTTP 422
   Use ProblemDetail.
   Set title to "Business Rule Violation".
   Set detail to ex.getMessage().

Constraints:
- No custom error wrapper classes — use ProblemDetail directly
- Use Collectors.toMap with a merge function to handle duplicate field names
- Return ProblemDetail directly (Spring Boot 3 serializes it as RFC 7807 JSON automatically)
```

## Lecture 6 — OpenAPI spec via SpringDoc + asking Claude to critique its own output

**Prompt 1 — Claude: add SpringDoc annotations**

```
Add SpringDoc OpenAPI annotations to OrderController.java.

Requirements:
- Add @Tag(name = "Orders", description = "Order management") on the class
- For the POST /api/orders method, add:
  - @Operation(summary = "Create a new order")
  - @ApiResponse for HTTP 201: description "Order created successfully",
    content schema pointing to OrderResponse
  - @ApiResponse for HTTP 400: description "Validation failed",
    content schema pointing to ProblemDetail
  - @ApiResponse for HTTP 422: description "Business rule violation",
    content schema pointing to ProblemDetail
- Use io.swagger.v3.oas.annotations imports

Return only the updated OrderController.java — do not regenerate other files.
```

**Prompt 2 — Claude: adversarial self-review prompt**

```
Review the OpenAPI documentation we just added to OrderController.java and
identify gaps. Specifically:

1. Are there any HTTP status codes that Spring Boot or Spring Security could
   return for this endpoint that are NOT documented with an @ApiResponse?
   Think about: framework-level errors, security filters, content negotiation.

2. Are there any request body fields in CreateOrderRequest or CreateOrderItemRequest
   that have no @Schema description — meaning the Swagger UI shows no explanation
   for what that field expects?

3. Is the @RequestBody itself annotated with @io.swagger.v3.oas.annotations.parameters.RequestBody
   to provide a description of the overall request? If not, should it be?

List each gap with a one-line suggested fix. Be critical — assume a developer
consuming this API has no other documentation.
```

**Prompt 3 — apply the fixes**

```
Add the missing @ApiResponse annotations you identified to OrderController.java.
Also add @Schema(description = "...") to each field in CreateOrderRequest and
CreateOrderItemRequest. Keep descriptions concise — one sentence each.

Return only the changed files.
```
