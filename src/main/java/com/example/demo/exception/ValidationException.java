package com.example.demo.exception;

public class ValidationException extends CustomException {
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR", 400);
    }

    public ValidationException(String field, String issue) {
        super(String.format("Validation failed for field '%s': %s", field, issue),
                "VALIDATION_ERROR", 400);
    }
}
