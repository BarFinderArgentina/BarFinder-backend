package com.tallerwebi.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tallerwebi.auth.dto.ForgotPasswordRequestDTO;
import com.tallerwebi.auth.dto.ResetPasswordRequestDTO;
import com.tallerwebi.shared.exception.GlobalExceptionHandler;
import com.tallerwebi.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class PasswordResetControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userServiceMock;

    @Mock
    private AuthService authServiceMock;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        org.springframework.validation.beanvalidation.LocalValidatorFactoryBean validator =
                new org.springframework.validation.beanvalidation.LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    public void testForgotPassword_ExitosoDevuelve200OK() throws Exception {
        ForgotPasswordRequestDTO requestDTO = new ForgotPasswordRequestDTO("usuario@barfinder.com");

        doNothing().when(authServiceMock).forgotPassword("usuario@barfinder.com");

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());

        verify(authServiceMock, times(1)).forgotPassword("usuario@barfinder.com");
    }

    @Test
    public void testForgotPassword_EmailInvalidoDevuelve400BadRequest() throws Exception {
        ForgotPasswordRequestDTO requestDTO = new ForgotPasswordRequestDTO("email-invalido");

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest());

        verify(authServiceMock, never()).forgotPassword(anyString());
    }

    @Test
    public void testResetPassword_ExitosoDevuelve200OK() throws Exception {
        ResetPasswordRequestDTO requestDTO = new ResetPasswordRequestDTO("usuario@barfinder.com", "123456", "NewPassword123!");

        doNothing().when(authServiceMock).confirmForgotPassword("usuario@barfinder.com", "123456", "NewPassword123!");

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset successfully."));

        verify(authServiceMock, times(1)).confirmForgotPassword("usuario@barfinder.com", "123456", "NewPassword123!");
    }

    @Test
    public void testResetPassword_CodigoInvalidoDevuelve400BadRequest() throws Exception {
        ResetPasswordRequestDTO requestDTO = new ResetPasswordRequestDTO("usuario@barfinder.com", "invalid-code", "NewPassword123!");

        doThrow(new IllegalArgumentException("El código de verificación proporcionado es incorrecto."))
                .when(authServiceMock).confirmForgotPassword("usuario@barfinder.com", "invalid-code", "NewPassword123!");

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El código de verificación proporcionado es incorrecto."));
    }

    @Test
    public void testResetPassword_ValidacionesFallanDevuelve400BadRequest() throws Exception {
        ResetPasswordRequestDTO requestDTO = new ResetPasswordRequestDTO("email-invalido", "", "123");

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest());

        verify(authServiceMock, never()).confirmForgotPassword(anyString(), anyString(), anyString());
    }
}
