package com.tallerwebi.dominio.excepcion;

public class PasswordIncorrecta extends LogueoErroneo {
    public PasswordIncorrecta() {
        super("La contraseña ingresada es incorrecta. Por favor, verifique su contraseña e intente nuevamente.");
    }
}
