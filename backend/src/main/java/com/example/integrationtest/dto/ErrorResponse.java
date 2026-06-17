package com.example.integrationtest.dto;

/**
 * Generic error response DTO used by all 4xx/5xx handlers (spec BR15).
 *
 * JSON shape: { "error": "...", "message": "..." }
 */
public class ErrorResponse {

    private final String error;
    private final String message;

    public ErrorResponse(String error, String message) {
        this.error = error;
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }
}
