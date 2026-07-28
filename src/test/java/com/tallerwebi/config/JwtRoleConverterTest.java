package com.tallerwebi.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class JwtRoleConverterTest {

    private ConfiguracionSeguridad configuracionSeguridad;
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    @BeforeEach
    public void setUp() {
        configuracionSeguridad = new ConfiguracionSeguridad();
        jwtAuthenticationConverter = configuracionSeguridad.jwtAuthenticationConverter();
    }

    @Test
    public void testConvertirJwtConGrupoCognitoROLE_CLIENTEAGrantedAuthority() {
        Jwt jwt = new Jwt(
                "token-value",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "RS256"),
                Map.of("sub", "user-uuid-123", "cognito:groups", List.of("ROLE_CLIENTE"))
        );

        AbstractAuthenticationToken authToken = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authToken);
        Collection<GrantedAuthority> authorities = authToken.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE")));
    }

    @Test
    public void testConvertirJwtConGrupoCognitoROLE_BARAGrantedAuthority() {
        Jwt jwt = new Jwt(
                "token-value",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "RS256"),
                Map.of("sub", "user-uuid-456", "cognito:groups", List.of("ROLE_BAR"))
        );

        AbstractAuthenticationToken authToken = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authToken);
        Collection<GrantedAuthority> authorities = authToken.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_BAR")));
    }

    @Test
    public void testConvertirJwtSinGruposCognitoDevuelveListaVacia() {
        Jwt jwt = new Jwt(
                "token-value",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "RS256"),
                Map.of("sub", "user-uuid-789")
        );

        AbstractAuthenticationToken authToken = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authToken);
        assertTrue(authToken.getAuthorities().isEmpty());
    }
}
