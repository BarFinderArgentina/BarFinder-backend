package com.tallerwebi.infraestructura;

import com.tallerwebi.usuario.*;
import com.tallerwebi.shared.*;
import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest // Configura el EntityManager y la BD en memoria automáticamente
@Import(RepositorioUsuarioImpl.class)
public class RepositorioUsuarioTest {

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void testQueAlAlmacenarUnUsuarioClienteSeAlmaceneCorrectamenteConLaCategoriaCliente(){
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        Usuario usuarioPersistido = repositorioUsuario.guardar(usuario);

        assertNotNull(usuarioPersistido);
        assertEquals("cliente1", usuarioPersistido.getUsername());
        assertEquals("Nombre-cliente-1", usuarioPersistido.getNombre());
        assertEquals("id-simulado-cognito-12345", usuarioPersistido.getCognitoId());
        assertEquals("usuarioPrueba@hotmail.com", usuarioPersistido.getEmail());
        assertEquals(RolUsuario.CLIENTE, usuarioPersistido.getRol());
    }

    @Test
    public void testQueAlAlmacenarUnUsuarioDuenioSeAlmaceneCorrectamenteConLaCategoriaDuenio(){
        Usuario usuario = new Usuario();
        usuario.setUsername("duenio1");
        usuario.setEmail("duenioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-duenio-1");

        Usuario usuarioPersistido = repositorioUsuario.guardar(usuario);

        assertNotNull(usuarioPersistido);
        assertEquals("duenio1", usuarioPersistido.getUsername());
        assertEquals("Nombre-duenio-1", usuarioPersistido.getNombre());
        assertEquals("id-simulado-cognito-12345", usuarioPersistido.getCognitoId());
        assertEquals("duenioPrueba@hotmail.com", usuarioPersistido.getEmail());
        assertEquals(RolUsuario.DUENIO, usuarioPersistido.getRol());
    }

    @Test
    public void testQueAlAlmacenarUnUsuarioEncargadoSeAlmaceneCorrectamenteConLaCategoriaEncargado(){
        Usuario usuario = new Usuario();
        usuario.setUsername("encargado1");
        usuario.setEmail("encargadoPrueba@hotmail.com");
        usuario.setRol(RolUsuario.ENCARGADO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-encargado-1");

        Usuario usuarioPersistido = repositorioUsuario.guardar(usuario);

        assertNotNull(usuarioPersistido);
        assertEquals("encargado1", usuarioPersistido.getUsername());
        assertEquals("Nombre-encargado-1", usuarioPersistido.getNombre());
        assertEquals("id-simulado-cognito-12345", usuarioPersistido.getCognitoId());
        assertEquals("encargadoPrueba@hotmail.com", usuarioPersistido.getEmail());
        assertEquals(RolUsuario.ENCARGADO, usuarioPersistido.getRol());
    }

    @Test
    public void queNoSePermitaAlmacenarUnUsuarioSinNombre(){
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setCognitoId("id-simulado-cognito-12345");

        assertThrows(PropertyValueException.class, () -> {
            repositorioUsuario.guardar(usuario);
            entityManager.flush();
        }, "Se esperaba que fallara porque el nombre es nulo");
    }

    @Test
    public void queNoSePermitaAlmacenarUnUsuarioSinCognitoID(){
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setNombre("Nombre-cliente-1");

        assertThrows(PropertyValueException.class, () -> {
            repositorioUsuario.guardar(usuario);
            entityManager.flush();
        }, "Se esperaba que fallara porque el CognitoID es nulo");
    }

    @Test
    public void queNoSePermitaAlmacenarUnUsuarioSinUsername(){
        Usuario usuario = new Usuario();
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        assertThrows(PropertyValueException.class, () -> {
            repositorioUsuario.guardar(usuario);
            entityManager.flush();
        }, "Se esperaba que fallara porque el Username es nulo");
    }

    @Test
    public void queNoSePermitaAlmacenarUnUsuarioSinEmail(){
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        assertThrows(PropertyValueException.class, () -> {
            repositorioUsuario.guardar(usuario);
            entityManager.flush();
        }, "Se esperaba que fallara porque el Email es nulo");
    }

    @Test
    public void queAlAlmacenarDosUsuariosYBusqueUnoPorEmailSeEncuentreCorrectamente() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setEmail("mailCliente1@hotmail.com");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        Usuario usuario2 = new Usuario();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("mailCliente2@hotmail.com");
        usuario2.setRol(RolUsuario.CLIENTE);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        repositorioUsuario.guardar(usuario);
        repositorioUsuario.guardar(usuario2);

        Usuario usuarioEncontrado = repositorioUsuario.buscarPorEmail("mailCliente1@hotmail.com");

        assertNotNull(usuarioEncontrado);
        assertEquals("cliente1", usuarioEncontrado.getUsername());
        assertEquals("Nombre-cliente-1", usuarioEncontrado.getNombre());
        assertEquals("id-simulado-cognito-12345", usuarioEncontrado.getCognitoId());
        assertEquals("mailCliente1@hotmail.com", usuarioEncontrado.getEmail());
        assertEquals(RolUsuario.CLIENTE, usuarioEncontrado.getRol());
    }

    @Test
    public void queAlAlmacenarDosUsuariosYBusqueUnoPorUsernameSeEncuentreCorrectamente() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setEmail("mailCliente1@hotmail.com");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        Usuario usuario2 = new Usuario();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("mailCliente2@hotmail.com");
        usuario2.setRol(RolUsuario.CLIENTE);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        repositorioUsuario.guardar(usuario);
        repositorioUsuario.guardar(usuario2);

        Usuario usuarioEncontrado = repositorioUsuario.buscarPorUsername("cliente2");

        assertNotNull(usuarioEncontrado);
        assertEquals("cliente2", usuarioEncontrado.getUsername());
        assertEquals("Nombre-cliente-2", usuarioEncontrado.getNombre());
        assertEquals("id-simulado-cognito-123452", usuarioEncontrado.getCognitoId());
        assertEquals("mailCliente2@hotmail.com", usuarioEncontrado.getEmail());
        assertEquals(RolUsuario.CLIENTE, usuarioEncontrado.getRol());
    }

    @Test
    public void queAlAlmacenarDosUsuariosYBusqueUnoPorUnEmailInexistenteDevuelvaNull() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setEmail("mailCliente1@hotmail.com");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        Usuario usuario2 = new Usuario();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("mailCliente2@hotmail.com");
        usuario2.setRol(RolUsuario.CLIENTE);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        repositorioUsuario.guardar(usuario);
        repositorioUsuario.guardar(usuario2);

        Usuario usuarioEncontrado = repositorioUsuario.buscarPorEmail("mailCliente@hotmail.com");

        assertNull(usuarioEncontrado);
    }

    @Test
    public void queAlAlmacenarDosUsuariosYBusqueUnoPorUnUsernameInexistenteDevuelvaNull() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setEmail("mailCliente1@hotmail.com");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        Usuario usuario2 = new Usuario();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("mailCliente2@hotmail.com");
        usuario2.setRol(RolUsuario.CLIENTE);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        repositorioUsuario.guardar(usuario);
        repositorioUsuario.guardar(usuario2);

        Usuario usuarioEncontrado = repositorioUsuario.buscarPorUsername("mailCliente@hotmail.com");

        assertNull(usuarioEncontrado);
    }
}
