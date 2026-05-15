package com.example.orders.domain;

import java.util.UUID;

public record OrderCreatedEvent(UUID orderId, Long customerId, int itemCount) {
}
