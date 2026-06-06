package com.fuelpanda.fleet.exception;

// For business rule violations (e.g., vehicle already allocated, shift not active)
// Returns 409 Conflict or 400 Bad Request — not 500
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
