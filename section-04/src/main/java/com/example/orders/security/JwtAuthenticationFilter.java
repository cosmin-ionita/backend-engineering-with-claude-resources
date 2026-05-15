package com.example.orders.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenService jwtTokenService;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return pathMatcher.match("/api/auth/**", request.getServletPath());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = extractToken(request);

            if (token != null && jwtTokenService.validateToken(token)) {
                String username = jwtTokenService.extractUsername(token);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, List.of());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            log.warn("Could not set authentication from JWT: {}", ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}

/*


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

*/