package com.tallerwebi.auth;

import com.tallerwebi.auth.dto.*;
import com.tallerwebi.user.UserRole;
import com.tallerwebi.user.UserService;
import com.tallerwebi.user.dto.UserResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private UserService userServiceMock;

    @Mock
    private AuthService authServiceMock;

    @Mock
    private PasswordResetService passwordResetServiceMock;

    @InjectMocks
    private AuthController authController;

    private LoginRequestDTO loginRequestDTO;
    private UserRegistrationRequestDTO registrationDTO;

    @BeforeEach
    public void setUp() {
        loginRequestDTO = new LoginRequestDTO("usuario@barfinder.com", "Password123!");
        registrationDTO = new UserRegistrationRequestDTO();
        registrationDTO.setEmail("newuser@barfinder.com");
        registrationDTO.setPassword("Password123!");
        registrationDTO.setName("Test User");
    }

    @Test
    public void testLoginExitosoDevuelve200OKConLoginResponseDTO() {
        UserResponseDTO userDTO = new UserResponseDTO();
        userDTO.setId(UUID.randomUUID());
        userDTO.setEmail("usuario@barfinder.com");
        userDTO.setName("Juan Perez");
        userDTO.setRole(UserRole.CUSTOMER);

        LoginResponseDTO responseDTO = new LoginResponseDTO(
                "mock-access-token",
                "mock-id-token",
                "mock-refresh-token",
                3600,
                "Bearer",
                userDTO
        );

        when(userServiceMock.login(any(LoginRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<?> responseEntity = authController.login(loginRequestDTO);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());

        LoginResponseDTO body = (LoginResponseDTO) responseEntity.getBody();
        assertEquals("mock-access-token", body.getAccessToken());
        assertEquals("mock-id-token", body.getIdToken());
        assertEquals(UserRole.CUSTOMER, body.getUser().getRole());
        verify(userServiceMock, times(1)).login(loginRequestDTO);
    }

    @Test
    public void testLoginFallidoDevuelve401Unauthorized() {
        when(userServiceMock.login(any(LoginRequestDTO.class)))
                .thenThrow(new RuntimeException("Credenciales inválidas"));

        ResponseEntity<?> responseEntity = authController.login(loginRequestDTO);

        assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
    }

    @Test
    public void testRegisterCustomerSuccess() {
        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setEmail("newuser@barfinder.com");
        when(userServiceMock.registerCustomer(any(UserRegistrationRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<?> response = authController.registerCustomer(registrationDTO);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    public void testRegisterCustomerFailure() {
        when(userServiceMock.registerCustomer(any(UserRegistrationRequestDTO.class)))
                .thenThrow(new RuntimeException("Email registered"));

        ResponseEntity<?> response = authController.registerCustomer(registrationDTO);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testRegisterOwnerSuccess() {
        UserResponseDTO responseDTO = new UserResponseDTO();
        when(userServiceMock.registerOwner(any(UserRegistrationRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<?> response = authController.registerOwner(registrationDTO);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    public void testRegisterOwnerFailure() {
        when(userServiceMock.registerOwner(any(UserRegistrationRequestDTO.class)))
                .thenThrow(new RuntimeException("Error"));

        ResponseEntity<?> response = authController.registerOwner(registrationDTO);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testRegisterManagerSuccess() {
        UserResponseDTO responseDTO = new UserResponseDTO();
        when(userServiceMock.registerManager(any(UserRegistrationRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<?> response = authController.registerManager(registrationDTO);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    public void testRegisterManagerFailure() {
        when(userServiceMock.registerManager(any(UserRegistrationRequestDTO.class)))
                .thenThrow(new RuntimeException("Error"));

        ResponseEntity<?> response = authController.registerManager(registrationDTO);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testConfirmAccountSuccess() {
        AccountConfirmationRequestDTO req = new AccountConfirmationRequestDTO();
        req.setEmail("test@test.com");
        req.setCode("123456");

        doNothing().when(authServiceMock).confirmAccount(anyString(), anyString());

        ResponseEntity<?> response = authController.confirmAccount(req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testConfirmAccountFailure() {
        AccountConfirmationRequestDTO req = new AccountConfirmationRequestDTO();
        doThrow(new RuntimeException("Invalid code")).when(authServiceMock).confirmAccount(any(), any());

        ResponseEntity<?> response = authController.confirmAccount(req);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testResendCodeSuccess() {
        ResendCodeRequestDTO req = new ResendCodeRequestDTO();
        req.setEmail("test@test.com");

        doNothing().when(authServiceMock).resendVerificationCode(anyString());

        ResponseEntity<?> response = authController.resendCode(req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testResendCodeFailure() {
        ResendCodeRequestDTO req = new ResendCodeRequestDTO();
        doThrow(new RuntimeException("Error")).when(authServiceMock).resendVerificationCode(any());

        ResponseEntity<?> response = authController.resendCode(req);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testChangePasswordSuccessWithHeader() {
        ChangePasswordRequestDTO req = new ChangePasswordRequestDTO();
        req.setCurrentPassword("old");
        req.setNewPassword("new");

        doNothing().when(authServiceMock).changePassword(eq("token123"), anyString(), anyString());

        ResponseEntity<?> response = authController.changePassword("Bearer token123", req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testChangePasswordFailure() {
        ChangePasswordRequestDTO req = new ChangePasswordRequestDTO();
        doThrow(new RuntimeException("Invalid pass")).when(authServiceMock).changePassword(any(), any(), any());

        ResponseEntity<?> response = authController.changePassword(null, req);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testForgotPasswordSuccess() {
        ForgotPasswordRequestDTO req = new ForgotPasswordRequestDTO();
        req.setEmail("user@test.com");

        doNothing().when(passwordResetServiceMock).createPasswordResetTokenForUser(anyString());

        ResponseEntity<?> response = authController.forgotPassword(req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testResetPasswordSuccess() {
        ResetPasswordRequestDTO req = new ResetPasswordRequestDTO();
        req.setToken("token123");
        req.setNewPassword("newPass");

        doNothing().when(passwordResetServiceMock).resetPassword(anyString(), anyString());

        ResponseEntity<?> response = authController.resetPassword(req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testResetPasswordFailure() {
        ResetPasswordRequestDTO req = new ResetPasswordRequestDTO();
        doThrow(new IllegalArgumentException("Token expired")).when(passwordResetServiceMock).resetPassword(any(), any());

        ResponseEntity<?> response = authController.resetPassword(req);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
