package com.attendance;

// Thrown when a student or attendance record that was asked for does not exist.
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
