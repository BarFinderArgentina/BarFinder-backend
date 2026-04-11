package com.tallerwebi.dominio.excepcion;

public class LogueoErroneo extends RuntimeException {
    public LogueoErroneo(String message) {
        super(message);
    }
}
