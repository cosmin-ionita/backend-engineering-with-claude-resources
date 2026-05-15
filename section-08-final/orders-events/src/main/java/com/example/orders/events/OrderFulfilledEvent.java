package com.example.orders.events;

import java.io.Serializable;
import java.util.UUID;

public record OrderFulfilledEvent(UUID orderId, Long customerId, String trackingNumber, String carrierName) implements Serializable {
}
