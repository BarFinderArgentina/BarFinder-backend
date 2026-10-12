package com.tallerwebi.auth.dto;

/**
 * Input DTO to request resending verification code.
 */
public class ResendCodeRequestDTO {

    private String email;

    public ResendCodeRequestDTO() {
    }

    public ResendCodeRequestDTO(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
