# Orders API Design Contract — v1

Generated via Claude Code design session before any implementation.
This document drives all prompt context in Section 2.


REST API Contract — Orders API v1

  ---
  Resources in scope

  - Order — the primary resource
  - Items — embedded in the order (no separate item management in v1)
  - Customers and Products are referenced by ID only — no CRUD for those here

  ---
  Endpoints

  POST /orders

  Create a new order. Status starts as PENDING.

  Request body:
  {
    "customerId": "uuid",
    "shippingAddress": {
      "street": "string",
      "city": "string",
      "postalCode": "string",
      "country": "string"
    },
    "items": [
      { "productId": "uuid", "quantity": 2 }
    ]
  }

  ┌─────────┬─────────────────────────────────────────────────────────────────────────────┐
  │         │                                                                             │
  ├─────────┼─────────────────────────────────────────────────────────────────────────────┤
  │ Success │ 201 Created + Location header                                               │
  ├─────────┼─────────────────────────────────────────────────────────────────────────────┤
  │ Errors  │ 400 malformed request, 422 constraint violation (empty items, quantity < 1) │
  └─────────┴─────────────────────────────────────────────────────────────────────────────┘

  ---
  GET /orders/{id}

  Fetch a single order by ID, including its items and current status.

  ┌─────────┬─────────────────────┐
  │         │                     │
  ├─────────┼─────────────────────┤
  │ Success │ 200 OK              │
  ├─────────┼─────────────────────┤
  │ Errors  │ 404 order not found │
  └─────────┴─────────────────────┘

  ---
  GET /orders?customerId={id}&status={status}&page={n}&size={n}

  List orders. All query params are optional filters.

  ┌─────────┬───────────────────────────────────────────────────────┐
  │         │                                                       │
  ├─────────┼───────────────────────────────────────────────────────┤
  │ Success │ 200 OK + paginated list                               │
  ├─────────┼───────────────────────────────────────────────────────┤
  │ Errors  │ 400 invalid filter value (e.g. unknown status string) │
  └─────────┴───────────────────────────────────────────────────────┘

  ---
  PATCH /orders/{id}/status

  Advance or cancel an order. Enforces valid transitions:
  - PENDING → CONFIRMED or CANCELLED
  - CONFIRMED → SHIPPED or CANCELLED
  - SHIPPED → DELIVERED
  - DELIVERED and CANCELLED are terminal — no further transitions allowed

  Request body:
  { "status": "CONFIRMED" }

  ┌─────────┬──────────────────────────────────────────────────────────────────────────────────────────────────────┐
  │         │                                                                                                      │
  ├─────────┼──────────────────────────────────────────────────────────────────────────────────────────────────────┤
  │ Success │ 200 OK                                                                                               │
  ├─────────┼──────────────────────────────────────────────────────────────────────────────────────────────────────┤
  │ Errors  │ 400 missing/invalid status value, 404 order not found, 409 transition not allowed from current state │
  └─────────┴──────────────────────────────────────────────────────────────────────────────────────────────────────┘

  ---
  Design decisions worth noting

  ┌────────────────────────────────────────────────────────────────────────────┬─────────────────────────────────────────────────────────────────────────────────────────────┐
  │                                  Decision                                  │                                          Reasoning                                          │
  ├────────────────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────┤
  │ Items are write-once (created with the order)                              │ Keeps v1 scope narrow; item editing is a v2 concern                                         │
  ├────────────────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────┤
  │ Status transitions via a dedicated sub-path (/status), not a generic PATCH │ Makes the intent explicit and lets you validate transitions without a full update parser    │
  ├────────────────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────┤
  │ 409 Conflict for invalid transitions                                       │ Distinguishes "bad input shape" (400) from "valid input but illegal in current state" (409) │
  ├────────────────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────┤
  │ No DELETE /orders/{id}                                                     │ Cancellation via status transition preserves audit history                                  │
  ├────────────────────────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────────────────────────┤
  │ Shipping address is denormalized into the order                            │ Reflects the address at time of order, not the customer's current address                   │
  └────────────────────────────────────────────────────────────────────────────┴─────────────────────────────────────────────────────────────────────────────────────────────┘


  Updated Error Status Codes

  The key distinction:
  - 400 — input is structurally wrong or fails field-level constraints (Spring's @Valid catches these)
  - 422 — input is well-formed and passes validation, but the requested operation is illegal given the current domain state

  Updated endpoint error codes

  ┌───────────────────────────┬──────────────────────────────────────────────────────────┬─────────────────────────────────────────────────────────────────────────┬─────────────────┐
  │         Endpoint          │                           400                            │                                   422                                   │       404       │
  ├───────────────────────────┼──────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────┼─────────────────┤
  │ POST /orders              │ Missing fields, invalid types, quantity < 1, empty items │ —                                                                       │ —               │
  ├───────────────────────────┼──────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────┼─────────────────┤
  │ GET /orders/{id}          │ —                                                        │ —                                                                       │ Order not found │
  ├───────────────────────────┼──────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────┼─────────────────┤
  │ GET /orders               │ Unknown status filter value                              │ —                                                                       │ —               │
  ├───────────────────────────┼──────────────────────────────────────────────────────────┼─────────────────────────────────────────────────────────────────────────┼─────────────────┤
  │ PATCH /orders/{id}/status │ Missing or unrecognized status value                     │ Transition illegal from current state (e.g. cancelling a SHIPPED order) │ Order not found │
  └───────────────────────────┴──────────────────────────────────────────────────────────┴─────────────────────────────────────────────────────────────────────────┴─────────────────┘

  409 is removed — what was previously a conflict is now correctly a 422 (it's a business rule violation, not a resource conflict).

  ---
  Error Response Envelope

  Both shapes extend RFC 7807. The standard fields (type, title, status, detail, instance) are always present. Each case adds one extension field.

  ---
  400 — Validation failure

  Field-level breakdown in a violations array.

  {
    "type": "https://orders-api.example.com/problems/validation-error",
    "title": "Validation Failed",
    "status": 400,
    "detail": "One or more fields failed validation.",
    "instance": "/orders",
    "violations": [
      {
        "field": "items",
        "message": "must not be empty"
      },
      {
        "field": "shippingAddress.postalCode",
        "message": "must not be blank"
      },
      {
        "field": "items[0].quantity",
        "message": "must be greater than 0"
      }
    ]
  }

  ---
  422 — Business rule violation

  Machine-readable errorCode instead of a field breakdown (there's no single field to blame).

  {
    "type": "https://orders-api.example.com/problems/business-rule-violation",
    "title": "Business Rule Violation",
    "status": 422,
    "detail": "Cannot cancel an order with status SHIPPED.",
    "instance": "/orders/3fa85f64-5717-4562-b3fc-2c963f66afa6/status",
    "errorCode": "ORDER_INVALID_STATUS_TRANSITION"
  }

  ---
  Design rationale

  ┌───────────────────────────────────┬────────────────────────────────────────────────────────────────────────────┐
  │              Choice               │                                    Why                                     │
  ├───────────────────────────────────┼────────────────────────────────────────────────────────────────────────────┤
  │ type as a URI                     │ RFC 7807 requires it; acts as stable documentation anchor per problem type │
  ├───────────────────────────────────┼────────────────────────────────────────────────────────────────────────────┤
  │ instance mirrors the request path │ Helps correlate errors in logs without needing a trace ID in v1            │
  ├───────────────────────────────────┼────────────────────────────────────────────────────────────────────────────┤
  │ violations only on 400            │ Business errors don't have a "field" — the whole operation is rejected     │
  ├───────────────────────────────────┼────────────────────────────────────────────────────────────────────────────┤
  │ errorCode only on 422             │ Gives clients a stable string to switch on without parsing detail          │
  ├───────────────────────────────────┼────────────────────────────────────────────────────────────────────────────┤
  │ detail is human-readable on both  │ For developers reading raw responses; not for end users                    │
  └───────────────────────────────────┴────────────────────────────────────────────────────────────────────────────┘