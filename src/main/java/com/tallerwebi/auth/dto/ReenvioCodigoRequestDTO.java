package com.tallerwebi.auth.dto;

/**
 * DTO de entrada para solicitar el reenvío del código de verificación.
 */
public class ReenvioCodigoRequestDTO {

    private String email;

    public ReenvioCodigoRequestDTO() {
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
