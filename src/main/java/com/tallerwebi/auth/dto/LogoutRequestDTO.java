package com.tallerwebi.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for explicit logout with Cognito Access Token.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogoutRequestDTO {
    private String accessToken;
}
