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
        when(servicioAutenticacionMock.registrarUsuario(datosBase.getEmail(), datosBase.getPassword(), "ROLE_CLIENTE"))
                .thenReturn("cognito-id-simulado");

        UsuarioResponseDTO response = servicioUsuario.registrarCliente(datosBase);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repositorioUsuarioMock, times(1)).guardar(captor.capture());

        Usuario usuarioGuardado = captor.getValue();
        assertEquals("test@test.com", usuarioGuardado.getEmail());
        assertEquals("testuser", usuarioGuardado.getUsername());
        assertEquals(RolUsuario.CLIENTE, usuarioGuardado.getRol());
        assertEquals("cognito-id-simulado", usuarioGuardado.getCognitoId());
        assertTrue(usuarioGuardado.isActivo());
        assertEquals("test@test.com", response.getEmail());
    }

    @Test
    public void testQuePermitaRegistrarUnDuenoExitosamente() {
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(null);
        when(servicioAutenticacionMock.registrarUsuario(datosBase.getEmail(), datosBase.getPassword(), "ROLE_BAR"))
                .thenReturn("cognito-id-dueno");

        UsuarioResponseDTO response = servicioUsuario.registrarDueno(datosBase);

        ArgumentCaptor<UsuarioDueno> captor = ArgumentCaptor.forClass(UsuarioDueno.class);
        verify(repositorioUsuarioMock, times(1)).guardar(captor.capture());

        UsuarioDueno duenoGuardado = captor.getValue();
        assertEquals(RolUsuario.DUENO, duenoGuardado.getRol());
        assertEquals("cognito-id-dueno", duenoGuardado.getCognitoId());
        assertEquals("test@test.com", response.getEmail());
    }

    @Test
    public void testQueAlIntentarRegistrarClienteConEmailExistenteLanceExcepcion() {
        Usuario usuarioExistente = new Usuario();
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(usuarioExistente);

        assertThrows(MailYaExistenteException.class, () -> {
            servicioUsuario.registrarCliente(datosBase);
        });

        verify(servicioAutenticacionMock, never()).registrarUsuario(anyString(), anyString(), anyString());
        verify(repositorioUsuarioMock, never()).guardar(any(Usuario.class));
    }

    @Test
    public void testQueAlIntentarRegistrarEncargadoConUsernameExistenteLanceExcepcion() {
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);

        Usuario usuarioExistente = new Usuario();
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(usuarioExistente);

        assertThrows(UsernameYaExistenteException.class, () -> {
            servicioUsuario.registrarEncargado(datosBase);
        });

        verify(servicioAutenticacionMock, never()).registrarUsuario(anyString(), anyString(), anyString());
        verify(repositorioUsuarioMock, never()).guardar(any(Usuario.class));
    }
}
