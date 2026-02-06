package com.example.demo.exception;

public class ResourceNotFoundException extends CustomException {
    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND", 404);
    }

    public ResourceNotFoundException(String resourceName, String resourceId) {
        super(String.format("%s with id '%s' not found", resourceName, resourceId),
                "RESOURCE_NOT_FOUND", 404);
    }
}
