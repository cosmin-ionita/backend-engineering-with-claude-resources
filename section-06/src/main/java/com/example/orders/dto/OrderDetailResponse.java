package com.example.orders.dto;

import java.util.List;
import java.util.UUID;

public record OrderDetailResponse(
        UUID orderId,
        Long customerId,
        String shippingAddress,
        String status,
        List<OrderItemResponse> items
) {}
