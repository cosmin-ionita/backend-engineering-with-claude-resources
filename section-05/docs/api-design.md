# Orders API Design Contract — v1

Generated via Claude Code design session before any implementation.
This document drives all prompt context in Section 2.

---

## Resources & Endpoints

| Method | Path | Description | Success | Errors |
|---|---|---|---|---|
| POST | /api/orders | Create a new order | 201 Created | 400, 422 |
| GET | /api/orders/{orderId} | Get order by ID | 200 OK | 404 |
| GET | /api/orders?customerId={id} | List orders for a customer | 200 OK | 400 |
| PATCH | /api/orders/{orderId}/status | Transition order status | 200 OK | 400, 404, 422 |

**Status code conventions:**
- `400 Bad Request` — malformed input or validation failure (missing fields, wrong types)
- `404 Not Found` — resource does not exist
- `422 Unprocessable Entity` — valid input that violates a business rule
  (e.g. cancelling a shipped order, referencing a non-existent product)
- `500 Internal Server Error` — unhandled server error (always possible, always document)
- `415 Unsupported Media Type` — client sent wrong Content-Type (framework-level)

**Order status lifecycle:**
```
PENDING → CONFIRMED → SHIPPED → DELIVERED
    ↘         ↘
   CANCELLED  CANCELLED   (not allowed after SHIPPED)
```

---

## Error Response Shapes

### 400 — Validation Error (RFC 7807 ProblemDetail)

```json
{
  "type": "about:blank",
  "title": "Validation Error",
  "status": 400,
  "detail": "Request validation failed",
  "instance": "/api/orders",
  "errors": {
    "customerId": "customerId is required",
    "items": "items cannot be empty",
    "items[0].quantity": "quantity must be at least 1"
  }
}
```

### 422 — Business Rule Violation (RFC 7807 ProblemDetail)

```json
{
  "type": "about:blank",
  "title": "Business Rule Violation",
  "status": 422,
  "detail": "Cannot cancel an order with status SHIPPED",
  "instance": "/api/orders/a1b2c3d4-e5f6-7890-abcd-ef1234567890/status"
}
```

---

## Notes
- All timestamps in ISO 8601 UTC
- All IDs use UUID (not Long) for order identifiers
- Customer and Product IDs remain Long (foreign key references)
- Section 2 implements POST /api/orders only — remaining endpoints added in later sections
