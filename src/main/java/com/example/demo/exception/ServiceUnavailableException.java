package com.example.demo.exception;

public class ServiceUnavailableException extends CustomException {
    public ServiceUnavailableException(String message) {
        super(message, "SERVICE_UNAVAILABLE", 503);
    }

    public ServiceUnavailableException() {
        super("Service is temporarily unavailable. Please try again later.",
                "SERVICE_UNAVAILABLE", 503);
    }
}
