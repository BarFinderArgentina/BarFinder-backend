package com.tallerwebi.dominio.excepcion;

public class MailYaExistenteException extends UsuarioNoCreado {
    public MailYaExistenteException() {
        super("El mail ya se encuentra registrado en el sistema.");
    }
}
