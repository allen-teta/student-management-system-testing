package com.attendance;

// Thrown when data breaks a business rule (duplicate ID, bad status, future date...).
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
