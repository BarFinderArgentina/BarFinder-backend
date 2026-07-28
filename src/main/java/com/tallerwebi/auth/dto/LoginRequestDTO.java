package com.tallerwebi.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para el inicio de sesión.
 */
public class LoginRequestDTO {

    @NotBlank(message = "El email o nombre de usuario es obligatorio")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    public LoginRequestDTO() {
    }

    public LoginRequestDTO(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
