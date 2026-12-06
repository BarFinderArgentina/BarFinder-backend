package com.tallerwebi.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tallerwebi.auth.dto.ChangePasswordRequestDTO;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.config.RateLimitInterceptor;
import com.tallerwebi.config.SecurityConfig;
import com.tallerwebi.shared.exception.GlobalExceptionHandler;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@ContextConfiguration(classes = {AuthController.class, SecurityConfig.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=https://cognito-idp.us-east-2.amazonaws.com/us-east-2_VC8Y8bmH6"
})
public class AuthSecurityWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @MockBean
    private RateLimitInterceptor rateLimitInterceptor;

    @BeforeEach
    void setUp() throws Exception {
        when(rateLimitInterceptor.preHandle(any(), any(), any())).thenReturn(true);
    }

    @Test
    @DisplayName("POST /api/v1/auth/change-password sin JWT responde 401 Unauthorized (no 403)")
    void testChangePasswordWithoutTokenReturns401() throws Exception {
        ChangePasswordRequestDTO req = new ChangePasswordRequestDTO("OldPass123!", "NewPass123!");

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/v1/auth/change-password con JWT válido responde 200 OK")
    void testChangePasswordWithJwtReturns200() throws Exception {
        ChangePasswordRequestDTO req = new ChangePasswordRequestDTO("OldPass123!", "NewPass123!");
        Jwt decodedJwt = Jwt.withTokenValue("valid-access-token")
                .header("alg", "RS256")
                .claim("sub", "user-sub-123")
                .claim("cognito:groups", List.of("ROLE_CLIENTE"))
                .build();
        when(jwtDecoder.decode("valid-access-token")).thenReturn(decodedJwt);
        doNothing().when(authService).changePassword("valid-access-token", "OldPass123!", "NewPass123!");

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer valid-access-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password updated successfully."));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login con credenciales inválidas responde 401 Unauthorized")
    void testLoginInvalidCredentialsReturns401() throws Exception {
        LoginRequestDTO req = new LoginRequestDTO("user@test.com", "wrong");
        when(userService.login(any(LoginRequestDTO.class)))
                .thenThrow(new UnauthenticatedException("Invalid username or password."));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password."));
    }
}
