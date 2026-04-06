package com.tallerwebi.dominio.excepcion;

public class UsuarioNoCreado extends RuntimeException {
    public UsuarioNoCreado(String message) {
        super(message);
    }
}
