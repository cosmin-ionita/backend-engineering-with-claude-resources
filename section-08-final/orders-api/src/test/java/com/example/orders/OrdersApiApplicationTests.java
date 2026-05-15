package com.example.orders;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class OrdersApiApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context starts without errors.
        // In Section 3 this will be backed by Testcontainers.
    }
}

/*

I want to extract the shared events into the orders-events module and
update orders-api to use them. Use separate agents for each module:

Agent 1 — orders-events module:
Working directory: orders-events/
- Create com.example.orders.events package
- Move these event definitions as Java records:
  - OrderCreatedEvent(UUID orderId, Long customerId, int itemCount)
  - OrderFulfilledEvent(UUID orderId, Long customerId, String trackingNumber,
    String carrierName)
- Add a new event: OrderCancelledEvent(UUID orderId, Long customerId,
  String reason)
- All records must be serializable (implement Serializable)
- Follow the orders-events CLAUDE.md: no Spring annotations, no business logic

Agent 2 — orders-api module:
Working directory: orders-api/
- Update imports in OrderServiceImpl to reference the events from the
  orders-events module instead of local domain classes
- Remove the old event records from com.example.orders.domain
- Update OrderNotificationListener and OrderAnalyticsListener to use
  the new event package
- Publish an OrderCancelledEvent in the cancelOrder method
- Follow the orders-api CLAUDE.md

The contract between agents: both must agree on the exact event record
signatures. Agent 1 defines them, Agent 2 consumes them.

*/