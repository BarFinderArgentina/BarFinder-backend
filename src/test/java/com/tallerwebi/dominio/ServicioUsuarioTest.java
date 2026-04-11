package com.tallerwebi.dominio;

import com.tallerwebi.dominio.excepcion.MailYaExistenteException;
import com.tallerwebi.dominio.excepcion.UsernameYaExistenteException;
import com.tallerwebi.dominio.excepcion.UsuarioNoCreado;
import com.tallerwebi.presentacion.DatosRegistroViewModel;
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

    // 1. Creamos Mocks (dobles) de las dependencias
    @Mock
    private RepositorioUsuario repositorioUsuarioMock;

    @Mock
    private ServicioAutenticacion servicioAutenticacionMock;

    // 2. Inyectamos los mocks en el servicio real que vamos a probar
    @InjectMocks
    private ServicioUsuarioImpl servicioUsuario;

    private DatosRegistroViewModel datosBase;

    @BeforeEach
    public void init() {
        datosBase = new DatosRegistroViewModel();
        datosBase.setEmail("test@test.com");
        datosBase.setUsername("testuser");
        datosBase.setPassword("123456");
        datosBase.setNombre("Nombre Test");
    }

    // --- TESTS DE CAMINO FELIZ (ÉXITOS) ---

    @Test
    public void testQuePermitaRegistrarUnClienteExitosamente() throws UsuarioNoCreado {
        // Preparación: Le decimos a los mocks cómo comportarse
        // 1. Que no encuentre el email
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);
        // 2. Que no encuentre el username
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(null);
        // 3. Que Cognito responda con un ID simulado
        when(servicioAutenticacionMock.registrarUsuario(datosBase.getEmail(), datosBase.getPassword(), "ROLE_CLIENTE"))
                .thenReturn("cognito-id-simulado");

        // Ejecución
        servicioUsuario.registrarCliente(datosBase);

        // Validación: Usamos ArgumentCaptor para atrapar el objeto que el servicio intentó guardar
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repositorioUsuarioMock, times(1)).guardar(captor.capture());

        Usuario usuarioGuardado = captor.getValue();
        assertEquals("test@test.com", usuarioGuardado.getEmail());
        assertEquals("testuser", usuarioGuardado.getUsername());
        assertEquals(RolUsuario.CLIENTE, usuarioGuardado.getRol());
        assertEquals("cognito-id-simulado", usuarioGuardado.getCognitoId());
        assertTrue(usuarioGuardado.isActivo());
    }

    @Test
    public void testQuePermitaRegistrarUnDuenoExitosamente() throws UsuarioNoCreado {
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(null);
        when(servicioAutenticacionMock.registrarUsuario(datosBase.getEmail(), datosBase.getPassword(), "ROLE_BAR"))
                .thenReturn("cognito-id-dueno");

        servicioUsuario.registrarDueno(datosBase);

        ArgumentCaptor<UsuarioDueno> captor = ArgumentCaptor.forClass(UsuarioDueno.class);
        verify(repositorioUsuarioMock, times(1)).guardar(captor.capture());

        UsuarioDueno duenoGuardado = captor.getValue();
        assertEquals(RolUsuario.DUENIO, duenoGuardado.getRol());
        assertEquals("cognito-id-dueno", duenoGuardado.getCognitoId());
    }

    // --- TESTS DE MANEJO DE ERRORES (EXCEPCIONES) ---

    @Test
    public void testQueAlIntentarRegistrarClienteConEmailExistenteLanceExcepcion() {
        // Preparación: Simulamos que la base de datos ya tiene un usuario con ese email
        Usuario usuarioExistente = new Usuario();
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(usuarioExistente);

        // Ejecución y Validación
        assertThrows(MailYaExistenteException.class, () -> {
            servicioUsuario.registrarCliente(datosBase);
        });

        // Verificamos que al fallar, NUNCA haya llamado a Cognito ni haya intentado guardar
        verify(servicioAutenticacionMock, never()).registrarUsuario(anyString(), anyString(), anyString());
        verify(repositorioUsuarioMock, never()).guardar(any(Usuario.class));
    }

    @Test
    public void testQueAlIntentarRegistrarEncargadoConUsernameExistenteLanceExcepcion() {
        // Preparación: Email no existe, pero Username sí existe
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);

        Usuario usuarioExistente = new Usuario();
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(usuarioExistente);

        // Ejecución y Validación
        assertThrows(UsernameYaExistenteException.class, () -> {
            servicioUsuario.registrarEncargado(datosBase);
        });

        verify(servicioAutenticacionMock, never()).registrarUsuario(anyString(), anyString(), anyString());
        verify(repositorioUsuarioMock, never()).guardar(any(Usuario.class));
    }

    @Test
    public void testQueSiFallaCognitoLaExcepcionSePropagueHaciaArriba() throws UsuarioNoCreado {
        when(repositorioUsuarioMock.buscarPorEmail(datosBase.getEmail())).thenReturn(null);
        when(repositorioUsuarioMock.buscarPorUsername(datosBase.getUsername())).thenReturn(null);

        // Simulamos que AWS Cognito se cae o rechaza la contraseña
        when(servicioAutenticacionMock.registrarUsuario(datosBase.getEmail(), datosBase.getPassword(), "ROLE_CLIENTE"))
                .thenThrow(new UsuarioNoCreado("Error de AWS"));

        assertThrows(UsuarioNoCreado.class, () -> {
            servicioUsuario.registrarCliente(datosBase);
        });

        // Verificamos que si AWS falla, NUNCA se guarde el usuario localmente en MySQL
        verify(repositorioUsuarioMock, never()).guardar(any(Usuario.class));
    }
}