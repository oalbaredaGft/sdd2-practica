package com.example.integrationtest.controller;

import com.example.integrationtest.dto.HealthResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health endpoint (spec BR5).
 *
 * GET /api/health → 200 { "status": "UP" }
 * Requires a valid JWT (configured in SecurityConfig).
 * Available on ALL Spring profiles.
 *
 * NOTE: Spring Boot Actuator is intentionally NOT used (spec BR14).
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse("UP"));
    }
}
