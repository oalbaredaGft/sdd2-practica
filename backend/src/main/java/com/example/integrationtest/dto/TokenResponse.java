package com.example.integrationtest.dto;

/**
 * Response DTO for a successful POST /api/auth/token (spec API contract, 200 OK).
 */
public class TokenResponse {

    private final String token;
    private final long expiresIn;

    public TokenResponse(String token, long expiresIn) {
        this.token = token;
        this.expiresIn = expiresIn;
    }

    public String getToken() {
        return token;
    }

    public long getExpiresIn() {
        return expiresIn;
    }
}
