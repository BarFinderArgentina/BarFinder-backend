package com.tallerwebi.shared.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("The provided email address is already registered.");
    }

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
