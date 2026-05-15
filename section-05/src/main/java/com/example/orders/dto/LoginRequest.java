package com.example.orders.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for user login")
public record LoginRequest(

        @Schema(description = "Username for authentication")
        @NotBlank(message = "username is required")
        @Size(max = 100, message = "username must not exceed 100 characters")
        String username,

        @Schema(description = "Password for authentication")
        @NotBlank(message = "password is required")
        @Size(max = 72, message = "password must not exceed 72 characters")
        String password
) {}
