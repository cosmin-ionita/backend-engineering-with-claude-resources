package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication response containing JWT tokens")
public record AuthResponse(

        @Schema(description = "Short-lived access token for API requests")
        String accessToken,

        @Schema(description = "Long-lived refresh token for obtaining new access tokens")
        String refreshToken
) {}
