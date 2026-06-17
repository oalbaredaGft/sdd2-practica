package com.example.integrationtest.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Local-only credential properties loaded from application-local.properties.
 * Never committed to VCS — see application-local.properties.example (spec BR9, BR10).
 */
@Validated
@ConfigurationProperties(prefix = "app.local.auth")
public class LocalAuthProperties {

    @NotBlank
    private String username;

    // SECURITY: stored with {noop} prefix in application-local.properties (spec BR17)
    // Explicit accepted trade-off: plaintext comparison for local-dev ONLY
    @NotBlank
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
