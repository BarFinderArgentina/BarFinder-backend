package com.tallerwebi.auth;

import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.usuario.RolUsuario;
import com.tallerwebi.usuario.ServicioUsuario;
import com.tallerwebi.usuario.dto.UsuarioResponseDTO;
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
    private ServicioUsuario servicioUsuarioMock;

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
        UsuarioResponseDTO usuarioDTO = new UsuarioResponseDTO();
        usuarioDTO.setId(UUID.randomUUID());
        usuarioDTO.setEmail("usuario@barfinder.com");
        usuarioDTO.setNombre("Juan Perez");
        usuarioDTO.setRol(RolUsuario.CLIENTE);

        LoginResponseDTO responseDTO = new LoginResponseDTO(
                "mock-access-token",
                "mock-id-token",
                "mock-refresh-token",
                3600,
                "Bearer",
                usuarioDTO
        );

        when(servicioUsuarioMock.login(any(LoginRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<?> responseEntity = authController.login(loginRequestDTO);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());

        LoginResponseDTO body = (LoginResponseDTO) responseEntity.getBody();
        assertEquals("mock-access-token", body.getAccessToken());
        assertEquals("mock-id-token", body.getIdToken());
        assertEquals(RolUsuario.CLIENTE, body.getUsuario().getRol());
        verify(servicioUsuarioMock, times(1)).login(loginRequestDTO);
    }

    @Test
    public void testLoginFallidoDevuelve401Unauthorized() {
        when(servicioUsuarioMock.login(any(LoginRequestDTO.class)))
                .thenThrow(new RuntimeException("Credenciales inválidas"));

        ResponseEntity<?> responseEntity = authController.login(loginRequestDTO);

        assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
    }
}
