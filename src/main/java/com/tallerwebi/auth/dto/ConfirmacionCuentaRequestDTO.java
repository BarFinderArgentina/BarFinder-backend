package com.tallerwebi.auth.dto;

/**
 * DTO de entrada para confirmar cuenta con el código enviado por AWS Cognito.
 */
public class ConfirmacionCuentaRequestDTO {

    private String email;
    private String codigo;

    public ConfirmacionCuentaRequestDTO() {
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
}
