package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Request body for creating a new order")
public record CreateOrderRequest(

        @Schema(description = "ID of the customer placing the order")
        @NotNull(message = "customerId is required")
        Long customerId,

        // @NotEmpty checks the list is non-null and non-empty.
        // @Valid is required to trigger validation on each CreateOrderItemRequest element.
        // Without @Valid, item-level constraints (@NotNull, @Min) are silently ignored.
        @Schema(description = "One or more items to include in the order")
        @NotEmpty(message = "items cannot be empty")
        @Size(max = 100, message = "order cannot have more than 100 items")
        @Valid
        List<CreateOrderItemRequest> items,

        @Schema(description = "Full shipping address for delivery")
        @NotBlank(message = "shippingAddress is required")
        @Size(max = 500, message = "shippingAddress must not exceed 500 characters")
        String shippingAddress
) {}
