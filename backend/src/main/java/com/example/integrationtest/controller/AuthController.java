package com.example.integrationtest.controller;

import com.example.integrationtest.config.JwtProperties;
import com.example.integrationtest.config.LocalAuthProperties;
import com.example.integrationtest.dto.ErrorResponse;
import com.example.integrationtest.dto.TokenRequest;
import com.example.integrationtest.dto.TokenResponse;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Local-only token endpoint (spec BR1, BR9, BR10, BR18).
 *
 * This controller bean is only instantiated when the "local" Spring profile is active.
 * If the application starts without -Dspring-boot.run.profiles=local this endpoint
 * simply does not exist and Spring returns 404.
 *
 * JWT claims produced (spec BR4):
 *   sub  = configured username
 *   iss  = app.jwt.issuer (local-integration-test)
 *   iat  = now (unix epoch seconds)
 *   exp  = iat + app.jwt.expirationSeconds (default 3600)
 *   alg  = HS256 (pinned, CWE-327)
 */
@Profile("local")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtProperties jwtProperties;
    private final LocalAuthProperties localAuthProperties;

    public AuthController(JwtProperties jwtProperties,
                          LocalAuthProperties localAuthProperties) {
        this.jwtProperties = jwtProperties;
        this.localAuthProperties = localAuthProperties;
    }

    /**
     * POST /api/auth/token
     *
     * 200 OK  → TokenResponse { token, expiresIn }
     * 400     → ErrorResponse if bean validation fails (handled by GlobalExceptionHandler)
     * 401     → ErrorResponse { "Unauthorized", "Bad credentials" } on credential mismatch
     */
    @PostMapping("/token")
    public ResponseEntity<?> token(@Valid @RequestBody TokenRequest request) {
        // SECURITY: constant-time comparison not required here since this endpoint is
        // local-dev only and never exposed in any shared or deployed environment (spec BR17)
        boolean credentialsMatch =
            localAuthProperties.getUsername().equals(request.getUsername()) &&
            localAuthProperties.getPassword().equals(request.getPassword());

        if (!credentialsMatch) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("Unauthorized", "Bad credentials"));
        }

        try {
            String token = generateToken(request.getUsername());
            return ResponseEntity.ok(new TokenResponse(token, jwtProperties.getExpirationSeconds()));
        } catch (Exception e) {
            // JWT signing failure — should never happen in practice given startup validation
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Internal Server Error", "Token generation failed"));
        }
    }

    /**
     * Generates a signed HS256 JWT with the required claims (spec BR4).
     *
     * SECURITY (CWE-327): JWSAlgorithm.HS256 is hardcoded — algorithm cannot be
     * influenced by any user-supplied input (no alg header in request, no alg param).
     */
    private String generateToken(String subject) throws Exception {
        byte[] secretBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);

        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(jwtProperties.getExpirationSeconds());

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
            .subject(subject)
            .issuer(jwtProperties.getIssuer())
            .issueTime(Date.from(now))
            .expirationTime(Date.from(expiry))
            .build();

        SignedJWT signedJWT = new SignedJWT(
            new JWSHeader(JWSAlgorithm.HS256),   // algorithm hardcoded, not derived from input
            claims
        );
        signedJWT.sign(new MACSigner(secretBytes));

        return signedJWT.serialize();
    }
}
