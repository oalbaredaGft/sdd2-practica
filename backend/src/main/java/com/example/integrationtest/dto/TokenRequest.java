package com.example.integrationtest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for POST /api/auth/token.
 *
 * Field declaration order is intentional: username FIRST, password SECOND.
 * This order governs which validation error is returned when both fields are
 * blank simultaneously (spec BR20 — DTO declaration order).
 */
public class TokenRequest {

    // username declared FIRST — guarantees it is reported first when both fields fail (spec BR20)
    @NotBlank(message = "username must not be blank")
    @Size(max = 50, message = "username must not exceed 50 characters")
    private String username;

    @NotBlank(message = "password must not be blank")
    @Size(max = 100, message = "password must not exceed 100 characters")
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
