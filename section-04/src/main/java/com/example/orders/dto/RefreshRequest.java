package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for refreshing an access token")
public record RefreshRequest(

        @Schema(description = "Valid refresh token issued during login")
        @NotBlank(message = "refreshToken is required")
        String refreshToken
) {}
