package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Response returned after successfully creating an order")
public record OrderResponse(

        @Schema(description = "Unique identifier of the newly created order")
        UUID orderId
) {}
