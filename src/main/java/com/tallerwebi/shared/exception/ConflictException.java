package com.tallerwebi.shared.exception;

/**
 * Exception thrown when a requested operation causes a state or data conflict (HTTP 409).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
