package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateOrderItemRequest(
        @Schema(description = "ID of the product to order", example = "42")
        @NotNull(message = "productId is required")
        Long productId,

        @Schema(description = "Number of units", example = "2")
        @Min(value = 1, message = "quantity must be at least 1")
        int quantity
) {
}
