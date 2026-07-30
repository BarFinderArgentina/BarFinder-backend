package com.tallerwebi.usuario;

import com.tallerwebi.auth.ServicioAutenticacion;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.shared.exception.MailYaExistenteException;
import com.tallerwebi.shared.exception.UsernameYaExistenteException;
import com.tallerwebi.usuario.dto.UsuarioResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ServicioUsuarioTest {

    @Mock
    private RepositorioUsuario repositorioUsuarioMock;

    @Mock
    private ServicioAutenticacion servicioAutenticacionMock;

    @InjectMocks
    private ServicioUsuarioImpl servicioUsuario;

    private RegistroUsuarioRequestDTO datosBase;

    @BeforeEach
    public void init() {
        datosBase = new RegistroUsuarioRequestDTO();
        datosBase.setEmail("test@test.com");
        datosBase.setUsername("testuser");
        datosBase.setPassword("123456");
        datosBase.setNombre("Nombre Test");
    }

    @Test
    public void testQuePermitaRegistrarUnClienteExitosamente() {
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(null);
        when(servicioAutenticacionMock.signUp(datosBase.getUsername(), datosBase.getEmail(), datosBase.getNombre(), datosBase.getPassword(), "ROLE_CLIENTE"))
                .thenReturn("cognito-id-simulado");

        UsuarioResponseDTO response = servicioUsuario.registrarCliente(datosBase);

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(repositorioUsuarioMock, times(1)).guardar(captor.capture());

        Cliente usuarioGuardado = captor.getValue();
        assertEquals("test@test.com", usuarioGuardado.getEmail());
        assertEquals("testuser", usuarioGuardado.getUsername());
        assertEquals(RolUsuario.CLIENTE, usuarioGuardado.getRol());
        assertEquals("cognito-id-simulado", usuarioGuardado.getCognitoId());
        assertTrue(usuarioGuardado.getActivo());
        assertEquals("test@test.com", response.getEmail());
    }

    @Test
    public void testQuePermitaRegistrarUnDuenoExitosamente() {
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(null);
        when(servicioAutenticacionMock.signUp(datosBase.getUsername(), datosBase.getEmail(), datosBase.getNombre(), datosBase.getPassword(), "ROLE_BAR"))
                .thenReturn("cognito-id-dueno");

        UsuarioResponseDTO response = servicioUsuario.registrarDueno(datosBase);

        ArgumentCaptor<Dueno> captor = ArgumentCaptor.forClass(Dueno.class);
        verify(repositorioUsuarioMock, times(1)).guardar(captor.capture());

        Dueno duenoGuardado = captor.getValue();
        assertEquals(RolUsuario.DUENO, duenoGuardado.getRol());
        assertEquals("cognito-id-dueno", duenoGuardado.getCognitoId());
        assertEquals("test@test.com", response.getEmail());
    }

    @Test
    public void testQueAlIntentarRegistrarClienteConEmailExistenteLanceExcepcion() {
        Cliente usuarioExistente = new Cliente();
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(usuarioExistente);

        assertThrows(MailYaExistenteException.class, () -> {
            servicioUsuario.registrarCliente(datosBase);
        });

        verify(servicioAutenticacionMock, never()).signUp(anyString(), anyString(), anyString(), anyString(), anyString());
        verify(repositorioUsuarioMock, never()).guardar(any(Usuario.class));
    }

    @Test
    public void testQueAlIntentarRegistrarEncargadoConUsernameExistenteLanceExcepcion() {
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);

        Cliente usuarioExistente = new Cliente();
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(usuarioExistente);

        assertThrows(UsernameYaExistenteException.class, () -> {
            servicioUsuario.registrarEncargado(datosBase);
        });

        verify(servicioAutenticacionMock, never()).signUp(anyString(), anyString(), anyString(), anyString(), anyString());
        verify(repositorioUsuarioMock, never()).guardar(any(Usuario.class));
    }

    @Test
    public void testLoginExitosoRetornaTokensYDatosUsuarioConRol() {
        LoginRequestDTO loginDTO = new LoginRequestDTO("cliente@barfinder.com", "Password123!");

        AuthenticationResultType authResult = AuthenticationResultType.builder()
                .accessToken("acc-token-123")
                .idToken("id-token-123")
                .refreshToken("ref-token-123")
                .expiresIn(3600)
                .tokenType("Bearer")
                .build();

        Cliente cliente = Cliente.builder()
                .email("cliente@barfinder.com")
                .nombreCompleto("Cliente Test")
                .username("clientetest")
                .build();

        when(servicioAutenticacionMock.initiateAuth(loginDTO.getEmail(), loginDTO.getPassword())).thenReturn(authResult);
        when(repositorioUsuarioMock.buscarPorEmail(loginDTO.getEmail())).thenReturn(cliente);

        LoginResponseDTO respuesta = servicioUsuario.login(loginDTO);

        assertNotNull(respuesta);
        assertEquals("acc-token-123", respuesta.getAccessToken());
        assertEquals("id-token-123", respuesta.getIdToken());
        assertEquals("ref-token-123", respuesta.getRefreshToken());
        assertEquals(3600, respuesta.getExpiresIn());
        assertEquals("Bearer", respuesta.getTokenType());
        assertNotNull(respuesta.getUsuario());
        assertEquals("cliente@barfinder.com", respuesta.getUsuario().getEmail());
        assertEquals(RolUsuario.CLIENTE, respuesta.getUsuario().getRol());
    }

    @Test
    public void testLoginFallaSiUsuarioNoExisteEnBaseDeDatosLocal() {
        LoginRequestDTO loginDTO = new LoginRequestDTO("noexiste@barfinder.com", "Password123!");

        AuthenticationResultType authResult = AuthenticationResultType.builder()
                .accessToken("acc-token-123")
                .build();

        when(servicioAutenticacionMock.initiateAuth(loginDTO.getEmail(), loginDTO.getPassword())).thenReturn(authResult);
        when(repositorioUsuarioMock.buscarPorEmail(loginDTO.getEmail())).thenReturn(null);
        when(repositorioUsuarioMock.buscarPorUsername(loginDTO.getEmail())).thenReturn(null);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> servicioUsuario.login(loginDTO));
        assertEquals("Usuario no encontrado.", exception.getMessage());
    }

    @Test
    public void testLoginFallaSiCognitoLanzaExcepcion() {
        LoginRequestDTO loginDTO = new LoginRequestDTO("cliente@barfinder.com", "wrongpass");

        when(servicioAutenticacionMock.initiateAuth(loginDTO.getEmail(), loginDTO.getPassword()))
                .thenThrow(new RuntimeException("Credenciales incorrectas en Cognito"));

        assertThrows(RuntimeException.class, () -> servicioUsuario.login(loginDTO));
        verify(repositorioUsuarioMock, never()).buscarPorEmail(anyString());
    }
}
