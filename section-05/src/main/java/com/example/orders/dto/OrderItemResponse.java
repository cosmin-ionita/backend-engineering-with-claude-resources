package com.example.orders.dto;

public record OrderItemResponse(
        Long productId,
        int quantity
) {}
