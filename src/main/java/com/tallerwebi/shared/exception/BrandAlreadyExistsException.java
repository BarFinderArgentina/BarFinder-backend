package com.tallerwebi.shared.exception;

/**
 * Exception thrown when an owner attempts to register more than one brand.
 */
public class BrandAlreadyExistsException extends RuntimeException {

    public BrandAlreadyExistsException() {
        super("The owner already has a registered brand.");
    }

    public BrandAlreadyExistsException(String message) {
        super(message);
    }
}
