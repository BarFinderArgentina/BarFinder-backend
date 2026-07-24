package com.tallerwebi.auth;

public interface ServicioAutenticacion {
    String registrarUsuario(String email, String password, String rol);
    void confirmarCuenta(String email, String codigoValidacion);
    void reenviarCodigoValidacion(String email);
}
