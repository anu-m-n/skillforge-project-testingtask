package com.example.demo.controller;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.ValidationException;
import com.example.demo.model.ApiResponse;
import com.example.demo.model.UserRequest;
import com.example.demo.service.DemoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/demo")
public class ErrorHandlingController {

    private static final Logger logger = LoggerFactory.getLogger(ErrorHandlingController.class);

    @Autowired
    private DemoService demoService;

    /**
     * Endpoint 1: Successful response (200 OK)
     * URL: GET /api/demo/success
     */
    @GetMapping("/success")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSuccess() {
        logger.info("Success endpoint called");
        Map<String, Object> data = demoService.performSuccessfulOperation();
        return ResponseEntity.ok(ApiResponse.success("Request processed successfully", data));
    }

    /**
     * Endpoint 2: Timeout scenario (408 Request Timeout)
     * URL: GET /api/demo/timeout
     */
    @GetMapping("/timeout")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTimeout() {
        logger.info("Timeout endpoint called");
        Map<String, Object> data = demoService.performTimeoutOperation();
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    /**
     * Endpoint 3: Retry logic demonstration (200 OK after retries)
     * URL: GET /api/demo/retry
     * This will retry 2 times before succeeding on the 3rd attempt
     */
    @GetMapping("/retry")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRetry() {
        logger.info("Retry endpoint called");
        demoService.resetAttemptCounter(); // Reset for fresh demo
        Map<String, Object> data = demoService.performOperationWithRetry();
        return ResponseEntity.ok(ApiResponse.success("Operation completed with retry logic", data));
    }

    /**
     * Endpoint 4: Resource not found (404 Not Found)
     * URL: GET /api/demo/not-found
     */
    @GetMapping("/not-found")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNotFound() {
        logger.info("Not found endpoint called");
        throw new ResourceNotFoundException("User", "12345");
    }

    /**
     * Endpoint 5: Internal server error (500 Internal Server Error)
     * URL: GET /api/demo/server-error
     */
    @GetMapping("/server-error")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getServerError() {
        logger.info("Server error endpoint called");
        // Simulate an unexpected error
        throw new RuntimeException("Unexpected database connection failure");
    }

    /**
     * Endpoint 6: Validation error (400 Bad Request)
     * URL: GET /api/demo/validation
     */
    @GetMapping("/validation")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getValidation() {
        logger.info("Validation endpoint called");
        throw new ValidationException("email", "Email format is invalid");
    }

    /**
     * Endpoint 7: Fallback response demonstration
     * URL: GET /api/demo/fallback
     * This will exhaust all retries and return fallback data
     */
    @GetMapping("/fallback")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFallback() {
        logger.info("Fallback endpoint called");

        // Create a scenario where retries will fail and fallback is used
        Map<String, Object> data = new HashMap<>();
        data.put("status", "fallback");
        data.put("message", "Primary service unavailable, using fallback data");
        data.put("fallbackData", Map.of(
                "cachedResults", "Sample cached data",
                "lastUpdated", "2026-02-05T10:00:00",
                "note", "This is fallback data when primary service fails"));

        return ResponseEntity.ok(ApiResponse.success("Fallback response provided", data));
    }

    /**
     * Endpoint 8: POST request with validation
     * URL: POST /api/demo/validate
     * Body: {"name": "John Doe", "email": "john@example.com", "phone":
     * "1234567890"}
     */
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateUser(@Valid @RequestBody UserRequest request) {
        logger.info("Validate endpoint called with data: {}", request);

        Map<String, Object> data = new HashMap<>();
        data.put("validated", true);
        data.put("user", request);
        data.put("message", "User data validated successfully");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User validation successful", data));
    }

    /**
     * Endpoint 9: Health check
     * URL: GET /api/demo/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Error Handling Demo API");
        health.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", health));
    }

    /**
     * Endpoint 10: Get all available endpoints
     * URL: GET /api/demo/endpoints
     */
    @GetMapping("/endpoints")
    public ResponseEntity<ApiResponse<Map<String, String>>> getEndpoints() {
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("GET /api/demo/success", "Successful response (200)");
        endpoints.put("GET /api/demo/timeout", "Timeout scenario (408)");
        endpoints.put("GET /api/demo/retry", "Retry logic demonstration (200 after retries)");
        endpoints.put("GET /api/demo/not-found", "Resource not found (404)");
        endpoints.put("GET /api/demo/server-error", "Internal server error (500)");
        endpoints.put("GET /api/demo/validation", "Validation error (400)");
        endpoints.put("GET /api/demo/fallback", "Fallback response demonstration");
        endpoints.put("POST /api/demo/validate", "Request validation (400 on invalid data)");
        endpoints.put("GET /api/demo/health", "Health check endpoint");
        endpoints.put("GET /api/demo/endpoints", "List all available endpoints");

        return ResponseEntity.ok(ApiResponse.success("Available endpoints", endpoints));
    }
}
