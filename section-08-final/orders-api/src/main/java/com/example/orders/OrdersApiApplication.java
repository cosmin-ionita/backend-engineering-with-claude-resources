package com.example.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrdersApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdersApiApplication.class, args);
    }
}

/*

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

*/