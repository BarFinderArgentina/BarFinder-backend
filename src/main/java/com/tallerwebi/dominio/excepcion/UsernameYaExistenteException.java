package com.tallerwebi.dominio.excepcion;

public class UsernameYaExistenteException extends UsuarioNoCreado {
    public UsernameYaExistenteException() {
        super("El usuario ya se encuentra registrado en el sistema.");
    }
}
