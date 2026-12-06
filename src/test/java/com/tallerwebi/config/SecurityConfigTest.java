package com.tallerwebi.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class SecurityConfigTest {

    @Test
    public void testPasswordEncoderAndJwtConverter() {
        SecurityConfig config = new SecurityConfig();
        PasswordEncoder encoder = config.passwordEncoder();
        assertNotNull(encoder);

        JwtAuthenticationConverter converter = config.jwtAuthenticationConverter();
        assertNotNull(converter);
    }

    @Test
    public void testJwtDecoderBeanInitialization() {
        SecurityConfig config = new SecurityConfig();
        ReflectionTestUtils.setField(config, "issuerUri", "https://cognito-idp.us-east-2.amazonaws.com/us-east-2_VC8Y8bmH6");
        ReflectionTestUtils.setField(config, "clientId", "2khbg32qg25k008sjd0lavj9dc");

        JwtDecoder decoder = config.jwtDecoder();
        assertNotNull(decoder);
    }
}
