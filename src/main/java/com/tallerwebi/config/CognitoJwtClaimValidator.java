package com.tallerwebi.config;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

/**
 * Validador estricto de claims para JWT emitidos por AWS Cognito.
 * Verifica que el claim 'aud' (en ID Tokens) o 'client_id' (en Access Tokens)
 * sea exactamente igual al Cognito Client ID configurado en la aplicación.
 */
public class CognitoJwtClaimValidator implements OAuth2TokenValidator<Jwt> {

    private final String clientId;

    public CognitoJwtClaimValidator(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        List<String> audience = jwt.getAudience();
        boolean audMatches = audience != null && audience.contains(clientId);

        String tokenClientId = jwt.getClaimAsString("client_id");
        boolean clientIdMatches = clientId != null && clientId.equals(tokenClientId);

        if (audMatches || clientIdMatches) {
            return OAuth2TokenValidatorResult.success();
        }

        OAuth2Error error = new OAuth2Error(
                "invalid_client",
                "Token was not issued for this audience",
                null
        );
        return OAuth2TokenValidatorResult.failure(error);
    }

    public String getClientId() {
        return clientId;
    }
}
