package com.tallerwebi.auth.dto;

import com.tallerwebi.user.dto.UserResponseDTO;

/**
 * Login response DTO containing AWS Cognito tokens and authenticated user profile.
 */
public class LoginResponseDTO {

    private String accessToken;
    private String idToken;
    private String refreshToken;
    private Integer expiresIn;
    private String tokenType;
    private UserResponseDTO user;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(String accessToken, String idToken, String refreshToken, Integer expiresIn, String tokenType, UserResponseDTO user) {
        this.accessToken = accessToken;
        this.idToken = idToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.tokenType = tokenType;
        this.user = user;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getIdToken() {
        return idToken;
    }

    public void setIdToken(String idToken) {
        this.idToken = idToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Integer getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Integer expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public UserResponseDTO getUser() {
        return user;
    }

    public void setUser(UserResponseDTO user) {
        this.user = user;
    }

    public UserResponseDTO getUsuario() {
        return user;
    }

    public void setUsuario(UserResponseDTO user) {
        this.user = user;
    }
}
