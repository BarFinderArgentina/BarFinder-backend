package com.tallerwebi.dominio.excepcion;

public class EmailNoExistente extends LogueoErroneo {
    public EmailNoExistente() {
        super("El email ingresado no se encuentra registrado en el sistema. Por favor, verifique su dirección de correo electrónico e intente nuevamente.");
    }
}
