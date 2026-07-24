package com.tallerwebi.shared.exception;

public class UsernameYaExistenteException extends RuntimeException {
    public UsernameYaExistenteException() {
        super("El nombre de usuario ingresado ya está en uso.");
    }
}
