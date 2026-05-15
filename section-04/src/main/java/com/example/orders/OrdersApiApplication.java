package com.example.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrdersApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdersApiApplication.class, args);
    }
}

/*

Generate a JwtTokenService class for JWT token generation and validation.

Package: com.example.orders.security

Requirements:
- Read the jwt.secret, jwt.expiration-ms, and jwt.refresh-expiration-ms
  properties from application.yml using @Value
- Use the io.jsonwebtoken (jjwt) library, version 0.12.6
- Sign tokens with HMAC-SHA256 (HS256)
- Access token method: generateAccessToken(String username) → String
  - Subject: username
  - Issued at: now
  - Expiration: now + expiration-ms
  - Sign with the secret key
- Refresh token method: generateRefreshToken(String username) → String
  - Same as access token but uses refresh-expiration-ms
- Validation method: validateToken(String token) → boolean
  - Return true if token is valid and not expired
  - Return false (not throw) on any validation failure
- Extract username method: extractUsername(String token) → String
- Private method to build the signing key: use Keys.hmacShaKeyFor(secret.getBytes())

Constraints:
- Constructor injection for @Value properties — do not use field injection
- No Lombok
- Use SecretKey type, not the deprecated SignatureAlgorithm approach
- Handle ExpiredJwtException, MalformedJwtException, and all JwtException subtypes
  in validateToken — log the error, return false

*/