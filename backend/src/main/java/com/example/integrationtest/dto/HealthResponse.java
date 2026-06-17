package com.example.integrationtest.dto;

/**
 * Response DTO for GET /api/health (spec BR5).
 *
 * JSON shape: { "status": "UP" }
 */
public class HealthResponse {

    private final String status;

    public HealthResponse(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
