package com.tallerwebi.shared.exception;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException() {
        super("The provided username is already taken.");
    }

    public UsernameAlreadyExistsException(String message) {
        super(message);
    }
}
