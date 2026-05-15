package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record OrderResponse(
        @Schema(description = "Unique identifier of the created order")
        UUID orderId
) {
}
