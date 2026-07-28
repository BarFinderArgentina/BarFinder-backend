package com.tallerwebi.usuario;

import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(RepositorioUsuarioImpl.class)
public class RepositorioUsuarioTest {

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void testQueAlAlmacenarUnUsuarioClienteSeAlmaceneCorrectamenteConLaCategoriaCliente() {
        Cliente usuario = Cliente.builder()
                .username("cliente1")
                .email("usuarioPrueba@hotmail.com")
                .cognitoId("id-simulado-cognito-12345")
                .nombreCompleto("Nombre-cliente-1")
                .activo(true)
                .build();

        Usuario usuarioPersistido = repositorioUsuario.guardar(usuario);

        assertNotNull(usuarioPersistido);
        assertTrue(usuarioPersistido instanceof Cliente);
        assertEquals("cliente1", ((Cliente) usuarioPersistido).getUsername());
        assertEquals("Nombre-cliente-1", usuarioPersistido.getNombreCompleto());
        assertEquals("id-simulado-cognito-12345", usuarioPersistido.getCognitoId());
        assertEquals("usuarioPrueba@hotmail.com", usuarioPersistido.getEmail());
        assertEquals(RolUsuario.CLIENTE, usuarioPersistido.getRol());
    }

    @Test
    public void testQueAlAlmacenarUnUsuarioDuenioSeAlmaceneCorrectamenteConLaCategoriaDuenio() {
        Dueno usuario = Dueno.builder()
                .email("duenioPrueba@hotmail.com")
                .cognitoId("id-simulado-cognito-12345")
                .nombreCompleto("Nombre-duenio-1")
                .activo(true)
                .build();

        Usuario usuarioPersistido = repositorioUsuario.guardar(usuario);

        assertNotNull(usuarioPersistido);
        assertTrue(usuarioPersistido instanceof Dueno);
        assertEquals("Nombre-duenio-1", usuarioPersistido.getNombreCompleto());
        assertEquals("id-simulado-cognito-12345", usuarioPersistido.getCognitoId());
        assertEquals("duenioPrueba@hotmail.com", usuarioPersistido.getEmail());
        assertEquals(RolUsuario.DUENO, usuarioPersistido.getRol());
    }

    @Test
    public void testQueAlAlmacenarUnUsuarioEncargadoSeAlmaceneCorrectamenteConLaCategoriaEncargado() {
        Encargado usuario = Encargado.builder()
                .email("encargadoPrueba@hotmail.com")
                .cognitoId("id-simulado-cognito-12345")
                .nombreCompleto("Nombre-encargado-1")
                .activo(true)
                .build();

        Usuario usuarioPersistido = repositorioUsuario.guardar(usuario);

        assertNotNull(usuarioPersistido);
        assertTrue(usuarioPersistido instanceof Encargado);
        assertEquals("Nombre-encargado-1", usuarioPersistido.getNombreCompleto());
        assertEquals("id-simulado-cognito-12345", usuarioPersistido.getCognitoId());
        assertEquals("encargadoPrueba@hotmail.com", usuarioPersistido.getEmail());
        assertEquals(RolUsuario.ENCARGADO, usuarioPersistido.getRol());
    }

    @Test
    public void queNoSePermitaAlmacenarUnUsuarioSinCognitoID() {
        Cliente usuario = Cliente.builder()
                .username("cliente1")
                .email("usuarioPrueba@hotmail.com")
                .nombreCompleto("Nombre-cliente-1")
                .build();

        assertThrows(PropertyValueException.class, () -> {
            repositorioUsuario.guardar(usuario);
            entityManager.flush();
        }, "Se esperaba que fallara porque el CognitoID es nulo");
    }

    @Test
    public void queNoSePermitaAlmacenarUnUsuarioSinEmail() {
        Cliente usuario = Cliente.builder()
                .username("cliente1")
                .cognitoId("id-simulado-cognito-12345")
                .nombreCompleto("Nombre-cliente-1")
                .build();

        assertThrows(PropertyValueException.class, () -> {
            repositorioUsuario.guardar(usuario);
            entityManager.flush();
        }, "Se esperaba que fallara porque el Email es nulo");
    }

    @Test
    public void queAlAlmacenarDosUsuariosYBusqueUnoPorEmailSeEncuentreCorrectamente() {
        Cliente usuario = Cliente.builder()
                .username("cliente1")
                .email("mailCliente1@hotmail.com")
                .cognitoId("id-simulado-cognito-12345")
                .nombreCompleto("Nombre-cliente-1")
                .build();

        Cliente usuario2 = Cliente.builder()
                .username("cliente2")
                .email("mailCliente2@hotmail.com")
                .cognitoId("id-simulado-cognito-123452")
                .nombreCompleto("Nombre-cliente-2")
                .build();

        repositorioUsuario.guardar(usuario);
        repositorioUsuario.guardar(usuario2);

        Usuario usuarioEncontrado = repositorioUsuario.buscarPorEmail("mailCliente1@hotmail.com");

        assertNotNull(usuarioEncontrado);
        assertTrue(usuarioEncontrado instanceof Cliente);
        assertEquals("cliente1", ((Cliente) usuarioEncontrado).getUsername());
        assertEquals("Nombre-cliente-1", usuarioEncontrado.getNombreCompleto());
        assertEquals("id-simulado-cognito-12345", usuarioEncontrado.getCognitoId());
        assertEquals("mailCliente1@hotmail.com", usuarioEncontrado.getEmail());
        assertEquals(RolUsuario.CLIENTE, usuarioEncontrado.getRol());
    }

    @Test
    public void queAlAlmacenarDosUsuariosYBusqueUnoPorUsernameSeEncuentreCorrectamente() {
        Cliente usuario = Cliente.builder()
                .username("cliente1")
                .email("mailCliente1@hotmail.com")
                .cognitoId("id-simulado-cognito-12345")
                .nombreCompleto("Nombre-cliente-1")
                .build();

        Cliente usuario2 = Cliente.builder()
                .username("cliente2")
                .email("mailCliente2@hotmail.com")
                .cognitoId("id-simulado-cognito-123452")
                .nombreCompleto("Nombre-cliente-2")
                .build();

        repositorioUsuario.guardar(usuario);
        repositorioUsuario.guardar(usuario2);

        Usuario usuarioEncontrado = repositorioUsuario.buscarPorUsername("cliente2");

        assertNotNull(usuarioEncontrado);
        assertTrue(usuarioEncontrado instanceof Cliente);
        assertEquals("cliente2", ((Cliente) usuarioEncontrado).getUsername());
        assertEquals("Nombre-cliente-2", usuarioEncontrado.getNombreCompleto());
        assertEquals("id-simulado-cognito-123452", usuarioEncontrado.getCognitoId());
        assertEquals("mailCliente2@hotmail.com", usuarioEncontrado.getEmail());
        assertEquals(RolUsuario.CLIENTE, usuarioEncontrado.getRol());
    }

    @Test
    public void queAlAlmacenarDosUsuariosYBusqueUnoPorUnEmailInexistenteDevuelvaNull() {
        Cliente usuario = Cliente.builder()
                .username("cliente1")
                .email("mailCliente1@hotmail.com")
                .cognitoId("id-simulado-cognito-12345")
                .nombreCompleto("Nombre-cliente-1")
                .build();

        Cliente usuario2 = Cliente.builder()
                .username("cliente2")
                .email("mailCliente2@hotmail.com")
                .cognitoId("id-simulado-cognito-123452")
                .nombreCompleto("Nombre-cliente-2")
                .build();

        repositorioUsuario.guardar(usuario);
        repositorioUsuario.guardar(usuario2);

        Usuario usuarioEncontrado = repositorioUsuario.buscarPorEmail("mailCliente@hotmail.com");

        assertNull(usuarioEncontrado);
    }

    @Test
    public void queAlAlmacenarDosUsuariosYBusqueUnoPorUnUsernameInexistenteDevuelvaNull() {
        Cliente usuario = Cliente.builder()
                .username("cliente1")
                .email("mailCliente1@hotmail.com")
                .cognitoId("id-simulado-cognito-12345")
                .nombreCompleto("Nombre-cliente-1")
                .build();

        Cliente usuario2 = Cliente.builder()
                .username("cliente2")
                .email("mailCliente2@hotmail.com")
                .cognitoId("id-simulado-cognito-123452")
                .nombreCompleto("Nombre-cliente-2")
                .build();

        repositorioUsuario.guardar(usuario);
        repositorioUsuario.guardar(usuario2);

        Usuario usuarioEncontrado = repositorioUsuario.buscarPorUsername("mailCliente@hotmail.com");

        assertNull(usuarioEncontrado);
    }
}
