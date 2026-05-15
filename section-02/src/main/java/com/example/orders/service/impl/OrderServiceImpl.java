package com.example.orders.service.impl;

import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.service.OrderService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    @Override
    public UUID createOrder(CreateOrderRequest request) {
        return UUID.randomUUID();
    }
}


/*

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

*/