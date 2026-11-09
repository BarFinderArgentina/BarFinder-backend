package com.tallerwebi.shared.exception;

/**
 * Exception thrown when a request lacks valid authentication credentials (HTTP 401 Unauthorized).
 */
public class UnauthenticatedException extends RuntimeException {

    public UnauthenticatedException(String message) {
        super(message);
    }
}
