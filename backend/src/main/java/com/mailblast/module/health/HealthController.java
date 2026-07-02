package com.mailblast.module.health;

import com.mailblast.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Simple health check endpoint for Phase 1 verification.
 *
 * For production health monitoring, use Spring Actuator at /actuator/health.
 * This endpoint provides a quick human-readable check.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Health", description = "Application health check")
public class HealthController {

    @Value("${spring.application.name:mail-blast}")
    private String appName;

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Returns application status — use /actuator/health for detailed checks")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.success(Map.of(
            "status",    "UP",
            "service",   appName,
            "version",   "1.0.0",
            "timestamp", Instant.now().toString()
        ), "Application is running");
    }
}
