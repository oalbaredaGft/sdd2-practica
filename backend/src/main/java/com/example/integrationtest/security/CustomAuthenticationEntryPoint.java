package com.example.integrationtest.security;

import com.example.integrationtest.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Custom AuthenticationEntryPoint that always returns a JSON body (spec BR15, BR21).
 *
 * Exception-to-message mapping (spec BR21):
 *   - No Authorization header / non-Bearer scheme (InsufficientAuthenticationException
 *     or OAuth2AuthenticationException with "Bearer" realm error)  → "Missing or invalid token"
 *   - Expired JWT (InvalidBearerTokenException whose description contains "expired")  → "Token expired"
 *   - All other failures (wrong sig, wrong iss, alg:none, non-HS256, malformed)       → "Invalid token"
 *
 * Spring Security's default behavior (empty 401 body) is intentionally replaced here (spec BR15).
 */
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public CustomAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        String message = resolveMessage(authException);

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ErrorResponse body = new ErrorResponse("Unauthorized", message);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    /**
     * Discriminates between the three distinct 401 messages required by spec BR21.
     *
     * With spring-security-oauth2-resource-server:
     * - Missing / non-Bearer header  → Spring raises InsufficientAuthenticationException
     *   (or an OAuth2AuthenticationException with no specific error description).
     * - Invalid/expired JWT          → Spring raises InvalidBearerTokenException,
     *   which extends OAuth2AuthenticationException.
     *
     * We detect "expired" by inspecting the error description produced by the
     * NimbusJwtDecoder / JwtTimestampValidator — it contains the word "expired".
     */
    private String resolveMessage(AuthenticationException authException) {
        if (authException instanceof InvalidBearerTokenException bearerEx) {
            String description = bearerEx.getError().getDescription();
            // SECURITY: check for token expiry by description keyword (spec BR21)
            if (description != null && description.toLowerCase().contains("expired")) {
                return "Token expired";
            }
            return "Invalid token";
        }

        if (authException instanceof OAuth2AuthenticationException oauthEx) {
            String description = oauthEx.getError().getDescription();
            if (description != null && description.toLowerCase().contains("expired")) {
                return "Token expired";
            }
            return "Invalid token";
        }

        // InsufficientAuthenticationException: no Authorization header or non-Bearer scheme
        return "Missing or invalid token";
    }
}
