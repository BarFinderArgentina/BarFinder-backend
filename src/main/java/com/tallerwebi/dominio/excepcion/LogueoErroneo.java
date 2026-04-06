package com.tallerwebi.dominio.excepcion;

public class LogueoErroneo extends RuntimeException {
    public LogueoErroneo() {
        super("El email o la contraseña ingresados son incorrectos. Por favor, intente nuevamente.");
    }
}
