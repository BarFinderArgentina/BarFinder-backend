package com.tallerwebi.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CognitoJwtClaimValidatorTest {

    private final String clientId = "2khbg32qg25k008sjd0lavj9dc";
    private CognitoJwtClaimValidator validator;

    @BeforeEach
    public void setUp() {
        validator = new CognitoJwtClaimValidator(clientId);
    }

    @Test
    public void testValidate_IdTokenMatchingAudience_Success() {
        Jwt jwt = Jwt.withTokenValue("mock-id-token")
                .header("alg", "RS256")
                .issuer("https://cognito-idp.us-east-2.amazonaws.com/us-east-2_VC8Y8bmH6")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .audience(List.of(clientId))
                .claim("sub", "user-123")
                .build();

        OAuth2TokenValidatorResult result = validator.validate(jwt);
        assertFalse(result.hasErrors());
    }

    @Test
    public void testValidate_AccessTokenMatchingClientId_Success() {
        Jwt jwt = Jwt.withTokenValue("mock-access-token")
                .header("alg", "RS256")
                .issuer("https://cognito-idp.us-east-2.amazonaws.com/us-east-2_VC8Y8bmH6")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .claim("client_id", clientId)
                .claim("sub", "user-123")
                .build();

        OAuth2TokenValidatorResult result = validator.validate(jwt);
        assertFalse(result.hasErrors());
    }

    @Test
    public void testValidate_IdTokenMismatchingAudience_Failure() {
        Jwt jwt = Jwt.withTokenValue("mock-id-token-wrong-client")
                .header("alg", "RS256")
                .issuer("https://cognito-idp.us-east-2.amazonaws.com/us-east-2_VC8Y8bmH6")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .audience(List.of("another-client-id"))
                .claim("sub", "user-123")
                .build();

        OAuth2TokenValidatorResult result = validator.validate(jwt);
        assertTrue(result.hasErrors());

        OAuth2Error error = result.getErrors().iterator().next();
        assertEquals("invalid_client", error.getErrorCode());
        assertEquals("Token was not issued for this audience", error.getDescription());
    }

    @Test
    public void testValidate_AccessTokenMismatchingClientId_Failure() {
        Jwt jwt = Jwt.withTokenValue("mock-access-token-wrong-client")
                .header("alg", "RS256")
                .issuer("https://cognito-idp.us-east-2.amazonaws.com/us-east-2_VC8Y8bmH6")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .claim("client_id", "different-client-id")
                .claim("sub", "user-123")
                .build();

        OAuth2TokenValidatorResult result = validator.validate(jwt);
        assertTrue(result.hasErrors());

        OAuth2Error error = result.getErrors().iterator().next();
        assertEquals("invalid_client", error.getErrorCode());
        assertEquals("Token was not issued for this audience", error.getDescription());
    }

    @Test
    public void testValidate_NeitherAudienceNorClientIdPresent_Failure() {
        Jwt jwt = Jwt.withTokenValue("mock-token-empty-claims")
                .header("alg", "RS256")
                .issuer("https://cognito-idp.us-east-2.amazonaws.com/us-east-2_VC8Y8bmH6")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .claim("sub", "user-123")
                .build();

        OAuth2TokenValidatorResult result = validator.validate(jwt);
        assertTrue(result.hasErrors());

        OAuth2Error error = result.getErrors().iterator().next();
        assertEquals("invalid_client", error.getErrorCode());
        assertEquals("Token was not issued for this audience", error.getDescription());
    }

    @Test
    public void testGetClientId() {
        assertEquals(clientId, validator.getClientId());
    }
}
