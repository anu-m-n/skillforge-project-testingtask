package com.example.demo.exception;

public class TimeoutException extends CustomException {
    public TimeoutException(String operation) {
        super(String.format("Operation '%s' timed out. Please try again later.", operation),
                "REQUEST_TIMEOUT", 408);
    }
}
