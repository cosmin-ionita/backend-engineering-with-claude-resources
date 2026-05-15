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

*/