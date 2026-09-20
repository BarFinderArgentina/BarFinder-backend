package com.tallerwebi.auth;

import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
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
    private ServicioAutenticacion servicioAutenticacionMock;

    @InjectMocks
    private AuthController authController;

    private LoginRequestDTO loginRequestDTO;

    @BeforeEach
    public void setUp() {
        loginRequestDTO = new LoginRequestDTO("usuario@barfinder.com", "Password123!");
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
}
