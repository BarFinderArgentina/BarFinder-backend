package com.tallerwebi.infraestructura;

import com.tallerwebi.local.*;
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
@Import({RepositorioLocalImpl.class, RepositorioUsuarioImpl.class})
public class RepositorioLocalTest {

    @Autowired
    private RepositorioLocal repositorioLocal;

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void queAlAlmacenar3LocalesAlBuscarTodosSeObtenganLos3Locales(){
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuario2 = new UsuarioDueno();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("usuarioPrueba2@hotmail.com");
        usuario2.setRol(RolUsuario.DUENIO);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        UsuarioDueno usuario3 = new UsuarioDueno();
        usuario3.setUsername("cliente3");
        usuario3.setEmail("usuarioPrueba3@hotmail.com");
        usuario3.setRol(RolUsuario.DUENIO);
        usuario3.setCognitoId("id-simulado-cognito-123453");
        usuario3.setNombre("Nombre-cliente-3");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);
        UsuarioDueno usuarioAlmacenado2 = (UsuarioDueno) repositorioUsuario.guardar(usuario2);
        UsuarioDueno usuarioAlmacenado3 = (UsuarioDueno) repositorioUsuario.guardar(usuario3);

        Local local = new Local();
        local.setNombre("Local Prueba");
        local.setDuenio(usuarioAlmacenado);

        Local local2 = new Local();
        local2.setNombre("Local Prueba 2");
        local2.setDuenio(usuarioAlmacenado2);

        Local local3 = new Local();
        local3.setNombre("Local Prueba 3");
        local3.setDuenio(usuarioAlmacenado3);

        Local localAlmacenado = repositorioLocal.guardar(local);
        Local localAlmacenado2 = repositorioLocal.guardar(local2);
        Local localAlmacenado3 = repositorioLocal.guardar(local3);

        List<Local> localesEncontrados = repositorioLocal.obtenerTodos();

        assertNotNull(localesEncontrados);
        assertEquals(3, localesEncontrados.size());
    }

    @Test
    public void queAlModificarLosDatosDeUnLocalAlBuscarPorIdSeObtenganLosDatosModificados(){
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);

        Local local = new Local();
        local.setNombre("Local Prueba");
        local.setDuenio(usuarioAlmacenado);

        Local localAlmacenado = repositorioLocal.guardar(local);

        localAlmacenado.setNombre("Local Prueba Modificado");

        Local localModificado = repositorioLocal.modificar(localAlmacenado);

        Local localEncontrado = repositorioLocal.buscarPorId(localModificado.getId());

        assertNotNull(localEncontrado);
        assertEquals(localAlmacenado.getId(), localModificado.getId());
        assertEquals("Local Prueba Modificado", localEncontrado.getNombre());
    }

    @Test
    public void queAlAlmacenar3LocalesAlBuscarPorIdSeObtengaElLocalCorrecto(){
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuario2 = new UsuarioDueno();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("usuarioPrueba2@hotmail.com");
        usuario2.setRol(RolUsuario.DUENIO);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        UsuarioDueno usuario3 = new UsuarioDueno();
        usuario3.setUsername("cliente3");
        usuario3.setEmail("usuarioPrueba3@hotmail.com");
        usuario3.setRol(RolUsuario.DUENIO);
        usuario3.setCognitoId("id-simulado-cognito-123453");
        usuario3.setNombre("Nombre-cliente-3");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);
        UsuarioDueno usuarioAlmacenado2 = (UsuarioDueno) repositorioUsuario.guardar(usuario2);
        UsuarioDueno usuarioAlmacenado3 = (UsuarioDueno) repositorioUsuario.guardar(usuario3);

        Local local = new Local();
        local.setNombre("Local Prueba");
        local.setDuenio(usuarioAlmacenado);

        Local local2 = new Local();
        local2.setNombre("Local Prueba 2");
        local2.setDuenio(usuarioAlmacenado2);

        Local local3 = new Local();
        local3.setNombre("Local Prueba 3");
        local3.setDuenio(usuarioAlmacenado3);

        Local localAlmacenado = repositorioLocal.guardar(local);
        Local localAlmacenado2 = repositorioLocal.guardar(local2);
        Local localAlmacenado3 = repositorioLocal.guardar(local3);

        Local localEncontrado = repositorioLocal.buscarPorId(localAlmacenado2.getId());

        assertNotNull(localEncontrado);
        assertEquals(localAlmacenado2.getId(), localEncontrado.getId());
        assertEquals(localAlmacenado2.getNombre(), localEncontrado.getNombre());
        assertEquals(localAlmacenado2.getDuenio().getId(), localEncontrado.getDuenio().getId());
    }

    @Test
    public void queAlAlmacenar3LocalesAlBuscarPorDuenioSeObtengaElLocalCorrecto(){
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuario2 = new UsuarioDueno();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("usuarioPrueba2@hotmail.com");
        usuario2.setRol(RolUsuario.DUENIO);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        UsuarioDueno usuario3 = new UsuarioDueno();
        usuario3.setUsername("cliente3");
        usuario3.setEmail("usuarioPrueba3@hotmail.com");
        usuario3.setRol(RolUsuario.DUENIO);
        usuario3.setCognitoId("id-simulado-cognito-123453");
        usuario3.setNombre("Nombre-cliente-3");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);
        UsuarioDueno usuarioAlmacenado2 = (UsuarioDueno) repositorioUsuario.guardar(usuario2);
        UsuarioDueno usuarioAlmacenado3 = (UsuarioDueno) repositorioUsuario.guardar(usuario3);

        Local local = new Local();
        local.setNombre("Local Prueba");
        local.setDuenio(usuarioAlmacenado);

        Local local2 = new Local();
        local2.setNombre("Local Prueba 2");
        local2.setDuenio(usuarioAlmacenado2);

        Local local3 = new Local();
        local3.setNombre("Local Prueba 3");
        local3.setDuenio(usuarioAlmacenado3);

        Local localAlmacenado = repositorioLocal.guardar(local);
        Local localAlmacenado2 = repositorioLocal.guardar(local2);
        Local localAlmacenado3 = repositorioLocal.guardar(local3);

        Local localEncontrado = repositorioLocal.buscarPorDuenio(usuarioAlmacenado);

        assertNotNull(localEncontrado);
        assertEquals(localAlmacenado.getId(), localEncontrado.getId());
        assertEquals(localAlmacenado.getNombre(), localEncontrado.getNombre());
        assertEquals(localAlmacenado.getDuenio().getId(), localEncontrado.getDuenio().getId());
    }

    @Test
    public void queAlAlmacenar3LocalesAlBuscarPorNombreSeObtengaElLocalCorrecto(){
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuario2 = new UsuarioDueno();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("usuarioPrueba2@hotmail.com");
        usuario2.setRol(RolUsuario.DUENIO);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        UsuarioDueno usuario3 = new UsuarioDueno();
        usuario3.setUsername("cliente3");
        usuario3.setEmail("usuarioPrueba3@hotmail.com");
        usuario3.setRol(RolUsuario.DUENIO);
        usuario3.setCognitoId("id-simulado-cognito-123453");
        usuario3.setNombre("Nombre-cliente-3");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);
        UsuarioDueno usuarioAlmacenado2 = (UsuarioDueno) repositorioUsuario.guardar(usuario2);
        UsuarioDueno usuarioAlmacenado3 = (UsuarioDueno) repositorioUsuario.guardar(usuario3);

        Local local = new Local();
        local.setNombre("Local Prueba");
        local.setDuenio(usuarioAlmacenado);

        Local local2 = new Local();
        local2.setNombre("Local Prueba 2");
        local2.setDuenio(usuarioAlmacenado2);

        Local local3 = new Local();
        local3.setNombre("Local Prueba 3");
        local3.setDuenio(usuarioAlmacenado3);

        Local localAlmacenado = repositorioLocal.guardar(local);
        Local localAlmacenado2 = repositorioLocal.guardar(local2);
        Local localAlmacenado3 = repositorioLocal.guardar(local3);

        Local localEncontrado = repositorioLocal.buscarPorNombre(localAlmacenado3.getNombre());

        assertNotNull(localEncontrado);
        assertEquals(localAlmacenado3.getId(), localEncontrado.getId());
        assertEquals(localAlmacenado3.getNombre(), localEncontrado.getNombre());
        assertEquals(localAlmacenado3.getDuenio().getId(), localEncontrado.getDuenio().getId());
    }

    @Test
    public void testQueAlAlmacenarUnLocalSeAlmaceneCorrectamente(){
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuario2 = (UsuarioDueno) repositorioUsuario.guardar(usuario);

        Local local = new Local();
        local.setNombre("Local Prueba");
        local.setDuenio(usuario2);

        Local localAlmacenado = repositorioLocal.guardar(local);

        assertNotNull(localAlmacenado);
        assertNotNull(localAlmacenado.getId());
        assertEquals("Local Prueba", localAlmacenado.getNombre());
        assertNotNull(localAlmacenado.getDuenio());
        assertEquals("cliente1", localAlmacenado.getDuenio().getUsername());
    }

    @Test
    public void queNoSePermitaAlmacenarUnLocalSinDuenio(){
        Local local = new Local();
        local.setNombre("Local Prueba");

        assertThrows(PropertyValueException.class, () -> {
            repositorioLocal.guardar(local);
            entityManager.flush();
        }, "Se esperaba que fallara porque el dueño es nulo");
    }

    @Test
    public void queNoSePermitaAlmacenarUnLocalSinNombre(){
        Local local = new Local();

        assertThrows(PropertyValueException.class, () -> {
            repositorioLocal.guardar(local);
            entityManager.flush();
        }, "Se esperaba que fallara porque el nombre es nulo");
    }
}
