package com.tallerwebi.auth;

import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;

public interface ServicioAutenticacion {
    String signUp(String username, String email, String name, String password, String rol);
    String signUp(String username, String email, String name, String password);
    String registrarUsuario(String email, String password, String rol);
    AuthenticationResultType initiateAuth(String username, String password);
    void confirmarCuenta(String email, String codigoValidacion);
    void reenviarCodigoValidacion(String email);
    void cambiarPassword(String accessToken, String passwordActual, String nuevaPassword);
}

