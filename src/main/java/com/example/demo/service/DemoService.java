package com.example.demo.service;

import com.example.demo.exception.ServiceUnavailableException;
import com.example.demo.exception.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class DemoService {

    private static final Logger logger = LoggerFactory.getLogger(DemoService.class);
    private final AtomicInteger attemptCounter = new AtomicInteger(0);

    /**
     * Simulates an operation that might fail and needs retry logic
     * Max 3 attempts (1 initial + 2 retries) with exponential backoff
     */
    @Retryable(value = {
            ServiceUnavailableException.class }, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2.0, maxDelay = 5000))
    public Map<String, Object> performOperationWithRetry() {
        int attempt = attemptCounter.incrementAndGet();
        logger.info("Attempt #{} - Trying to perform operation...", attempt);

        // Simulate failure on first 2 attempts, success on 3rd
        if (attempt < 3) {
            logger.warn("Attempt #{} failed - Service unavailable, will retry...", attempt);
            attemptCounter.set(attempt); // Keep the counter for next retry
            throw new ServiceUnavailableException("External service is temporarily unavailable");
        }

        logger.info("Attempt #{} succeeded!", attempt);
        attemptCounter.set(0); // Reset counter after success

        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "Operation completed successfully after " + attempt + " attempts");
        result.put("totalAttempts", attempt);
        return result;
    }

    /**
     * Fallback method when all retry attempts are exhausted
     */
    @Recover
    public Map<String, Object> recoverFromFailure(ServiceUnavailableException ex) {
        logger.error("All retry attempts exhausted. Returning fallback response.");
        attemptCounter.set(0); // Reset counter

        Map<String, Object> fallbackResponse = new HashMap<>();
        fallbackResponse.put("status", "fallback");
        fallbackResponse.put("message", "Service is currently unavailable. Using cached/fallback data.");
        fallbackResponse.put("fallbackData", "This is a fallback response after all retries failed");
        fallbackResponse.put("suggestion", "Please try again in a few minutes");
        return fallbackResponse;
    }

    /**
     * Simulates a timeout scenario
     */
    public Map<String, Object> performLongOperation() throws InterruptedException {
        logger.info("Starting long operation...");

        // Simulate a long-running operation
        Thread.sleep(6000); // 6 seconds - exceeds typical timeout

        Map<String, Object> result = new HashMap<>();
        result.put("status", "completed");
        result.put("message", "Long operation completed");
        return result;
    }

    /**
     * Simulates a timeout that throws TimeoutException
     */
    public Map<String, Object> performTimeoutOperation() {
        logger.info("Starting operation that will timeout...");

        try {
            Thread.sleep(6000); // Simulate long operation
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TimeoutException("Operation interrupted");
        }

        // This will trigger timeout
        throw new TimeoutException("Data Processing");
    }

    /**
     * Simulates a successful operation
     */
    public Map<String, Object> performSuccessfulOperation() {
        logger.info("Performing successful operation...");

        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "Operation completed successfully");
        result.put("data", Map.of(
                "id", 12345,
                "name", "Sample Data",
                "timestamp", System.currentTimeMillis()));
        return result;
    }

    /**
     * Reset the attempt counter (useful for testing)
     */
    public void resetAttemptCounter() {
        attemptCounter.set(0);
    }
}
