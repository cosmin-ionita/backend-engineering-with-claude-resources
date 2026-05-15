package com.example.orders.events;

import java.io.Serializable;
import java.util.UUID;

public record OrderCreatedEvent(UUID orderId, Long customerId, int itemCount) implements Serializable {
}
