package com.tallerwebi.shared.exception;

public class MailYaExistenteException extends RuntimeException {
    public MailYaExistenteException() {
        super("El email ingresado ya se encuentra registrado en el sistema.");
    }
}
