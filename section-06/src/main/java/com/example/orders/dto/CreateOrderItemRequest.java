package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "A single line item within an order")
public record CreateOrderItemRequest(

        @Schema(description = "ID of the product being ordered")
        @NotNull(message = "productId is required")
        Long productId,

        @Schema(description = "Number of units to order — must be at least 1")
        @Min(value = 1, message = "quantity must be at least 1")
        int quantity
) {}
