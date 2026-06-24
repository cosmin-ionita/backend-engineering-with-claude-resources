# Section 04 — Auth & Security — Prompts

All Claude prompts used in this section (9 prompts), in lecture order. Each prompt is reproduced verbatim from the course scripts.

## Lecture 11 — JWT Auth with Spring Security 6: Filter Chain & Token Refresh

**Prompt 1 — Claude: generate JwtTokenService**

```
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
```

**Prompt 2 — Claude: generate JwtAuthenticationFilter**

```
Generate a JwtAuthenticationFilter that extends OncePerRequestFilter.

Package: com.example.orders.security

Requirements:
- Extract the JWT from the Authorization header (Bearer scheme)
- If no Authorization header or not Bearer: do nothing, continue the filter chain
  (let Spring Security handle the 401)
- If Bearer token present:
  - Validate the token using JwtTokenService
  - If valid: extract username, create a UsernamePasswordAuthenticationToken
    with an empty authorities list, set it in SecurityContextHolder
  - If invalid: do nothing, continue the chain (Spring Security returns 401)
- Never throw exceptions from this filter — all error cases result in
  "continue chain without authentication"

Constraints:
- Constructor injection for JwtTokenService
- No Lombok
- Do NOT set the response status directly — let the SecurityFilterChain
  authorization rules handle 401/403
- Override shouldNotFilter to skip /api/auth/** paths
```

**Prompt 3 — Claude: generate SecurityConfig**

```
Replace the existing SecurityConfig.java in com.example.orders.config with a
proper JWT security configuration.

Requirements:
- @Configuration, @EnableWebSecurity
- Inject JwtAuthenticationFilter via constructor
- SecurityFilterChain bean:
  - Disable CSRF (stateless API, no cookies)
  - Session management: STATELESS (SessionCreationPolicy.STATELESS)
  - Authorization rules:
    - Permit all: /api/auth/**, /swagger-ui/**, /api-docs/**, /v3/api-docs/**,
      /actuator/health
    - All other requests: authenticated
  - Add JwtAuthenticationFilter before UsernamePasswordAuthenticationFilter
  - Exception handling: configure authenticationEntryPoint to return 401
    with a ProblemDetail body (RFC 7807), not Spring's default HTML error page
- PasswordEncoder bean: BCryptPasswordEncoder
- AuthenticationManager bean: from AuthenticationConfiguration

Constraints:
- Constructor injection only
- No Lombok
- Use the lambda DSL for Spring Security 6 (not the deprecated chain methods)
- The authenticationEntryPoint must write a ProblemDetail JSON response with
  status 401, title "Unauthorized", and detail from the AuthenticationException message
```

**Prompt 4 — Claude: generate AuthController**

```
Generate an AuthController with login and token refresh endpoints.

Package: com.example.orders.controller

Requirements:
- @RestController, @RequestMapping("/api/auth")
- @Tag(name = "Authentication")
- POST /api/auth/login
  - Accept LoginRequest record (username: String, password: String)
  - Use AuthenticationManager to authenticate
  - On success: return AuthResponse record with accessToken and refreshToken
  - On failure: Spring Security handles the 401 via the authenticationEntryPoint
- POST /api/auth/refresh
  - Accept RefreshRequest record (refreshToken: String)
  - Validate the refresh token using JwtTokenService
  - If valid: generate a new access token, return AuthResponse
  - If invalid: return 401 with ProblemDetail

Also generate the DTO records:
- LoginRequest(String username, String password) in com.example.orders.dto
- RefreshRequest(String refreshToken) in com.example.orders.dto
- AuthResponse(String accessToken, String refreshToken) in com.example.orders.dto

Constraints:
- Constructor injection only
- No Lombok
- @Valid on request bodies
- @NotBlank on all DTO fields
```

## Lecture 12 — Security audit mode: prompting Claude to review its own Spring Security config

**Prompt 1 — Claude: adversarial security review**

```
Review the Spring Security configuration we just built — SecurityConfig.java,
JwtAuthenticationFilter.java, and JwtTokenService.java — as a security auditor.

Check each of these attack surfaces and tell me if we have a gap:

1. CORS: Is CORS configured? If not, what's the risk for a browser-based client?
2. CSRF: We disabled it — is that correct for a stateless JWT API, or did we
   create a risk?
3. Token storage: We're returning tokens in the response body. Are there any
   risks with how the client stores them?
4. Token revocation: If a user's account is compromised, can we invalidate
   their existing tokens?
5. Timing attacks: Is token comparison done in constant time? Is there a
   timing side-channel in our validation?
6. Error information leakage: Do our 401 responses reveal whether the username
   was wrong vs the password was wrong?
7. Brute force protection: Is there any rate limiting on the login endpoint?
8. Header injection: Can an attacker inject values into the Authorization
   header parsing that cause unexpected behavior?
9. Algorithm confusion: Could an attacker send a token signed with 'none'
   algorithm and bypass validation?

For each gap, rate it: CRITICAL, HIGH, MEDIUM, or LOW.
Suggest a concrete fix for anything rated HIGH or above.
```

**Prompt 2 — Claude: apply critical fixes**

```
Apply fixes for the two most critical gaps you identified. For each fix:
- Show me the exact code change
- Explain what attack it prevents

Do not fix everything — I want to prioritize. Start with whatever you rated
CRITICAL or HIGH.

Constraints:
- Keep the fixes minimal — don't restructure the entire security config
- If CORS needs configuring, allow http://localhost:3000 and http://localhost:5173
  for local frontend development, with explicit allowed methods and headers
- Use existing Spring Security 6 DSL — no external libraries
```

## Lecture 13 — Input validation, SQL injection via JPQL, and what Claude misses by default

**Prompt 1 — Claude: generate a vulnerable query**

```
Add a search endpoint to OrderController:
GET /api/orders/search?status={status}

Requirements:
- Accept status as a String query parameter
- Find all orders matching that status
- Use a custom @Query in OrderRepository with JPQL
- Return List<OrderDetailResponse>

Add the method to OrderService and implement it in OrderServiceImpl.

Constraints:
- Constructor injection only
- No Lombok
- @Transactional(readOnly = true) on the service method
```

**Prompt 2 — Claude: ask what it missed**

```
Review the search endpoint we just created. I want you to find the security
gaps you did NOT address. Specifically:

1. Is the status parameter validated against the OrderStatus enum, or can a
   client pass any string?
2. Is the @Query using parameterized binding or string concatenation?
3. What happens if the client sends an empty string or a very long string?
4. Are there any other input validation gaps in the existing codebase that we
   haven't addressed?

Scan all controllers and DTOs. For each gap, show the current code and the fix.
```

**Prompt 3 — Claude: apply the fixes**

```
Apply these fixes:

1. Change the search endpoint to accept OrderStatus enum directly instead
   of a raw String. Spring will return 400 automatically if the value doesn't
   match the enum.

2. Add @Size(max = 500) to the shippingAddress field in CreateOrderRequest.

3. Verify that all @Query annotations in OrderRepository use parameterized
   binding (colon-prefixed parameters), not string concatenation.

Return only the changed files.
```
