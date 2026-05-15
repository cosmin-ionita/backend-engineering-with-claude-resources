package com.example.orders.dto;

public record OrderStatsResponse(
        long totalOrders,
        long pendingOrders,
        long shippedOrders,
        long cancelledOrders
) {
}
