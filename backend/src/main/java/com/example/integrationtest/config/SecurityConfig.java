package com.example.integrationtest.config;

import com.example.integrationtest.security.CustomAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Security configuration.
 *
 * Design decisions:
 * - SecurityFilterChain applies to ALL Spring profiles (spec BR18).
 *   Only the AuthController bean is @Profile("local")-gated.
 * - JWT decoder is pinned to HS256 only (spec BR2, CWE-327).
 *   NimbusJwtDecoder.withSecretKey() + MacAlgorithm.HS256 rejects any other alg.
 * - CORS is configured via CorsConfigurationSource bean (not @CrossOrigin)
 *   so preflight OPTIONS requests pass through BEFORE the JWT filter (spec BR6).
 * - Session management is STATELESS — no HttpSession (REST API).
 * - CSRF disabled — stateless JWT API, no cookie-based auth.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtProperties jwtProperties;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;

    // SECURITY: read allowed origin from config — no hardcoded URLs (override via K8s ConfigMap)
    @Value("${cors.allowed-origin:http://localhost:4200}")
    private String corsAllowedOrigin;

    public SecurityConfig(JwtProperties jwtProperties,
                          CustomAuthenticationEntryPoint authenticationEntryPoint) {
        this.jwtProperties = jwtProperties;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // SECURITY: disable CSRF — stateless JWT API, no cookies (spec BR12)
            .csrf(csrf -> csrf.disable())

            // CORS: apply before authentication filters so preflight succeeds (spec BR6)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Session: stateless — no HttpSession created or used
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Authorization rules
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/token").permitAll()
                // H2 console — accessible in local profile (h2.console.enabled=false in prod)
                .requestMatchers("/h2-console/**").permitAll()
                // Public GET endpoints for all CRUD resources
                .requestMatchers(org.springframework.http.HttpMethod.GET,
                    "/api/health",
                    "/api/artists", "/api/artists/**",
                    "/api/genres",  "/api/genres/**",
                    "/api/albums",  "/api/albums/**",
                    "/api/songs",   "/api/songs/**").permitAll()
                .anyRequest().authenticated()
            )

            // Allow H2 console to render in iframe (local only — h2.console.enabled guards this)
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))

            // JWT resource server — HS256 only (spec BR2, CWE-327)
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.decoder(jwtDecoder()))
                // SECURITY: custom entry point replaces Spring's default empty-body 401 (spec BR15, BR21)
                .authenticationEntryPoint(authenticationEntryPoint)
            )

            // Override the default entry point for all authentication failures
            .exceptionHandling(ex ->
                ex.authenticationEntryPoint(authenticationEntryPoint));

        return http.build();
    }

    /**
     * JWT decoder pinned to HS256.
     *
     * NimbusJwtDecoder.withSecretKey() with MacAlgorithm.HS256 causes Nimbus to
     * enforce alg=HS256 in the JWT header. Tokens with alg:none, alg:RS256, or any
     * other algorithm are rejected before signature verification (spec BR2, CWE-327).
     *
     * The issuer is validated via JwtValidators.createDefaultWithIssuer() so tokens
     * with a different iss claim are rejected with "Invalid token" (spec BR4).
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        byte[] secretBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(secretBytes, "HmacSHA256");

        NimbusJwtDecoder decoder = NimbusJwtDecoder
            .withSecretKey(secretKey)
            // SECURITY: pin algorithm to HS256 — rejects alg:none and any non-HS256 (CWE-327)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

        // Validate issuer claim (spec BR4)
        decoder.setJwtValidator(
            org.springframework.security.oauth2.jwt.JwtValidators
                .createDefaultWithIssuer(jwtProperties.getIssuer())
        );

        return decoder;
    }

    /**
     * CORS configuration applied globally to all /api/** routes (spec BR6).
     *
     * Access-Control-Allow-Credentials is intentionally NOT set to avoid
     * exposing cookies (spec BR6, CWE-16).
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // SECURITY: explicit origin — no wildcard * (spec BR6)
        config.setAllowedOrigins(List.of(corsAllowedOrigin));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setMaxAge(3600L);

        // SECURITY: AllowCredentials NOT set (omitted == false) — no cookies (spec BR6, CWE-16)
        // config.setAllowCredentials(false); // deliberately omitted per spec

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
