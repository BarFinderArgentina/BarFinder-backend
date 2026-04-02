package com.tallerwebi.dominio;

public interface ServicioAutenticacion {

    // Devuelve el ID único del usuario generado por el proveedor
    String registrarUsuario(String email, String password, String rol);

    void confirmarCuenta(String email, String codigoValidacion);

    void reenviarCodigoValidacion(String email);

}