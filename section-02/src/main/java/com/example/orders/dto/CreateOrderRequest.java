package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
        @Schema(description = "ID of the customer placing the order", example = "1234")
        @NotNull(message = "customerId is required")
        Long customerId,

        @Schema(description = "Line items in the order")
        @NotEmpty
        @Valid
        List<CreateOrderItemRequest> items,

        @Schema(description = "Full shipping address", example = "123 Main St, Springfield, IL 62701")
        @NotBlank(message = "shippingAddress is required")
        String shippingAddress
) {
}
