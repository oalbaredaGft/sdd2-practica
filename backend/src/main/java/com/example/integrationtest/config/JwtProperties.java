package com.example.integrationtest.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Strongly-typed configuration for JWT properties.
 *
 * @Validated triggers Bean Validation at startup — if the secret is shorter than
 * 32 characters the application fails fast with a clear error message (spec BR3).
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    // SECURITY: minimum 32 chars enforced at startup via @Size — prevents weak HS256 keys (spec BR3)
    @NotBlank
    @Size(min = 32, message = "app.jwt.secret must be at least 32 characters for HS256 security")
    private String secret;

    @NotBlank
    private String issuer;

    private long expirationSeconds = 3600;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    public void setExpirationSeconds(long expirationSeconds) {
        this.expirationSeconds = expirationSeconds;
    }
}
