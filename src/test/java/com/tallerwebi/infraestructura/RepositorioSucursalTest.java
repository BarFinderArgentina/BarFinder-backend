package com.tallerwebi.infraestructura;

import com.tallerwebi.sucursal.*;
import com.tallerwebi.local.*;
import com.tallerwebi.usuario.*;
import com.tallerwebi.item.*;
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
@Import({RepositorioSucursalImpl.class, RepositorioLocalImpl.class, RepositorioUsuarioImpl.class})
public class RepositorioSucursalTest {

    @Autowired
    private RepositorioSucursal repositorioSucursal;

    @Autowired
    private RepositorioLocal repositorioLocal;

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void testQueNoMePermitaAlmacenarUnaSucursalSinNombre(){
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);

        UsuarioEncargado usuarioEncargado = new UsuarioEncargado();
        usuarioEncargado.setUsername("encargado");
        usuarioEncargado.setEmail("encargadoPrueba@hotmail.com");
        usuarioEncargado.setRol(RolUsuario.ENCARGADO);
        usuarioEncargado.setCognitoId("id-simulado-cognito-12345-encargado");
        usuarioEncargado.setNombre("Nombre-encargado-1");

        UsuarioEncargado usuarioEncargadoAlmacenado = (UsuarioEncargado) repositorioUsuario.guardar(usuarioEncargado);

        Local local = new Local();
        local.setNombre("Local de prueba");
        local.setDuenio(usuarioAlmacenado);

        Local localAlmacenado = repositorioLocal.guardar(local);

        Sucursal sucursal = new Sucursal();
        sucursal.setLocal(localAlmacenado);
        sucursal.setAceptaReservas(true);
        sucursal.setEncargado(usuarioEncargadoAlmacenado);
        sucursal.setCapacidad(1L);

        assertThrows(PropertyValueException.class, () -> {
            repositorioSucursal.guardar(sucursal);
            entityManager.flush(); // Forzar la ejecución de la consulta para detectar la excepción
        });
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnaSucursalSinLocal() {
        Sucursal sucursal = new Sucursal();
        sucursal.setNombre("Sucursal sin local");
        sucursal.setAceptaReservas(true);
        sucursal.setCapacidad(10L);

        assertThrows(PropertyValueException.class, () -> {
            repositorioSucursal.guardar(sucursal);
            entityManager.flush(); // Forzar la ejecución de la consulta para detectar la excepción
        });
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnaSucursalSinEncargado() {
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);

        Local local = new Local();
        local.setNombre("Local de prueba");
        local.setDuenio(usuarioAlmacenado);

        Local localAlmacenado = repositorioLocal.guardar(local);

        Sucursal sucursal = new Sucursal();
        sucursal.setLocal(localAlmacenado);
        sucursal.setNombre("Sucursal de prueba");
        sucursal.setAceptaReservas(true);
        sucursal.setCapacidad(1L);

        assertThrows(PropertyValueException.class, () -> {
            repositorioSucursal.guardar(sucursal);
            entityManager.flush(); // Forzar la ejecución de la consulta para detectar la excepción
        });
    }

    @Test
    public void testQueAlBuscarUnaSucursalPorSuIdSeObtengaLaSucursalCorrecta() {
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);

        UsuarioEncargado encargado1 = new UsuarioEncargado();
        encargado1.setUsername("encargado1");
        encargado1.setEmail("encargado1@hotmail.com");
        encargado1.setNombre("encargado1");
        encargado1.setRol(RolUsuario.ENCARGADO);
        encargado1.setCognitoId("cognito-encargado-1");
        UsuarioEncargado encargadoAlmacenado1 = (UsuarioEncargado) repositorioUsuario.guardar(encargado1);

        UsuarioEncargado encargado2 = new UsuarioEncargado();
        encargado2.setUsername("encargado2");
        encargado2.setEmail("encargado2@hotmail.com");
        encargado2.setNombre("encargado2");
        encargado2.setRol(RolUsuario.ENCARGADO);
        encargado2.setCognitoId("cognito-encargado-2");
        UsuarioEncargado encargadoAlmacenado2 = (UsuarioEncargado) repositorioUsuario.guardar(encargado2);

        UsuarioEncargado encargado3 = new UsuarioEncargado();
        encargado3.setUsername("encargado3");
        encargado3.setEmail("encargado3@hotmail.com");
        encargado3.setNombre("encargado3");
        encargado3.setRol(RolUsuario.ENCARGADO);
        encargado3.setCognitoId("cognito-encargado-3");
        UsuarioEncargado encargadoAlmacenado3 = (UsuarioEncargado) repositorioUsuario.guardar(encargado3);

        Local local = new Local();
        local.setNombre("Local de prueba");
        local.setDuenio(usuarioAlmacenado);

        Local localAlmacenado = repositorioLocal.guardar(local);

        Sucursal sucursal = new Sucursal();
        sucursal.setLocal(localAlmacenado);
        sucursal.setNombre("Sucursal de prueba");
        sucursal.setAceptaReservas(true);
        sucursal.setEncargado(encargadoAlmacenado1);
        sucursal.setCapacidad(1L);

        Sucursal sucursal2 = new Sucursal();
        sucursal2.setLocal(localAlmacenado);
        sucursal2.setNombre("Sucursal de prueba 2");
        sucursal2.setAceptaReservas(true);
        sucursal2.setEncargado(encargadoAlmacenado2);
        sucursal2.setCapacidad(1L);

        Sucursal sucursal3 = new Sucursal();
        sucursal3.setLocal(localAlmacenado);
        sucursal3.setNombre("Sucursal de prueba 3");
        sucursal3.setAceptaReservas(true);
        sucursal3.setEncargado(encargadoAlmacenado3);
        sucursal3.setCapacidad(1L);

        Sucursal sucursalAlmacenada = repositorioSucursal.guardar(sucursal);
        Sucursal sucursalAlmacenada2 = repositorioSucursal.guardar(sucursal2);
        Sucursal sucursalAlmacenada3 = repositorioSucursal.guardar(sucursal3);

        Sucursal sucursalBuscada = repositorioSucursal.buscarPorId(sucursalAlmacenada.getId());
        Sucursal sucursalBuscada2 = repositorioSucursal.buscarPorId(sucursalAlmacenada2.getId());
        Sucursal sucursalBuscada3 = repositorioSucursal.buscarPorId(sucursalAlmacenada3.getId());

        assertNotNull(sucursalBuscada);
        assertEquals(sucursalAlmacenada.getId(), sucursalBuscada.getId());
        assertEquals("Sucursal de prueba", sucursalBuscada.getNombre());
        assertNotNull(sucursalBuscada2);
        assertEquals(sucursalAlmacenada2.getId(), sucursalBuscada2.getId());
        assertEquals("Sucursal de prueba 2", sucursalBuscada2.getNombre());
        assertNotNull(sucursalBuscada3);
        assertEquals(sucursalAlmacenada3.getId(), sucursalBuscada3.getId());
        assertEquals("Sucursal de prueba 3", sucursalBuscada3.getNombre());
    }

    @Test
    public void testQueAlTener3SucursalesAlmacenadasYSolicitarlasTodasMeTraigaLasTres() {
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);

        UsuarioEncargado encargado1 = new UsuarioEncargado();
        encargado1.setUsername("encargado1");
        encargado1.setEmail("encargado1@hotmail.com");
        encargado1.setNombre("encargado1");
        encargado1.setRol(RolUsuario.ENCARGADO);
        encargado1.setCognitoId("cognito-encargado-1");
        UsuarioEncargado encargadoAlmacenado1 = (UsuarioEncargado) repositorioUsuario.guardar(encargado1);

        UsuarioEncargado encargado2 = new UsuarioEncargado();
        encargado2.setUsername("encargado2");
        encargado2.setEmail("encargado2@hotmail.com");
        encargado2.setNombre("encargado2");
        encargado2.setRol(RolUsuario.ENCARGADO);
        encargado2.setCognitoId("cognito-encargado-2");
        UsuarioEncargado encargadoAlmacenado2 = (UsuarioEncargado) repositorioUsuario.guardar(encargado2);

        UsuarioEncargado encargado3 = new UsuarioEncargado();
        encargado3.setUsername("encargado3");
        encargado3.setEmail("encargado3@hotmail.com");
        encargado3.setNombre("encargado3");
        encargado3.setRol(RolUsuario.ENCARGADO);
        encargado3.setCognitoId("cognito-encargado-3");
        UsuarioEncargado encargadoAlmacenado3 = (UsuarioEncargado) repositorioUsuario.guardar(encargado3);

        Local local = new Local();
        local.setNombre("Local de prueba");
        local.setDuenio(usuarioAlmacenado);

        Local localAlmacenado = repositorioLocal.guardar(local);

        Sucursal sucursal = new Sucursal();
        sucursal.setLocal(localAlmacenado);
        sucursal.setNombre("Sucursal de prueba");
        sucursal.setAceptaReservas(true);
        sucursal.setEncargado(encargadoAlmacenado1);
        sucursal.setCapacidad(1L);

        Sucursal sucursal2 = new Sucursal();
        sucursal2.setLocal(localAlmacenado);
        sucursal2.setNombre("Sucursal de prueba 2");
        sucursal2.setAceptaReservas(true);
        sucursal2.setEncargado(encargadoAlmacenado2);
        sucursal2.setCapacidad(1L);

        Sucursal sucursal3 = new Sucursal();
        sucursal3.setLocal(localAlmacenado);
        sucursal3.setNombre("Sucursal de prueba 3");
        sucursal3.setAceptaReservas(true);
        sucursal3.setEncargado(encargadoAlmacenado3);
        sucursal3.setCapacidad(1L);

        repositorioSucursal.guardar(sucursal);
        repositorioSucursal.guardar(sucursal2);
        repositorioSucursal.guardar(sucursal3);

        List<Sucursal> sucursales = repositorioSucursal.obtenerTodasLasSucursales();

        assertNotNull(sucursales);
        assertEquals(3, sucursales.size());
    }

    @Test
    public void testQueAlTener3SucursalesAlmacenadasEnUnLocalY1EnOtroYSolicitarLasSucursalesDelPrimerLocalMeTraigaLasTres() {
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);

        UsuarioEncargado encargado1 = new UsuarioEncargado();
        encargado1.setUsername("encargado1");
        encargado1.setEmail("encargado1@hotmail.com");
        encargado1.setNombre("encargado1");
        encargado1.setRol(RolUsuario.ENCARGADO);
        encargado1.setCognitoId("cognito-encargado-1");
        UsuarioEncargado encargadoAlmacenado1 = (UsuarioEncargado) repositorioUsuario.guardar(encargado1);

        UsuarioEncargado encargado2 = new UsuarioEncargado();
        encargado2.setUsername("encargado2");
        encargado2.setEmail("encargado2@hotmail.com");
        encargado2.setNombre("encargado2");
        encargado2.setRol(RolUsuario.ENCARGADO);
        encargado2.setCognitoId("cognito-encargado-2");
        UsuarioEncargado encargadoAlmacenado2 = (UsuarioEncargado) repositorioUsuario.guardar(encargado2);

        UsuarioEncargado encargado3 = new UsuarioEncargado();
        encargado3.setUsername("encargado3");
        encargado3.setEmail("encargado3@hotmail.com");
        encargado3.setNombre("encargado3");
        encargado3.setRol(RolUsuario.ENCARGADO);
        encargado3.setCognitoId("cognito-encargado-3");
        UsuarioEncargado encargadoAlmacenado3 = (UsuarioEncargado) repositorioUsuario.guardar(encargado3);

        Local local = new Local();
        local.setNombre("Local de prueba");
        local.setDuenio(usuarioAlmacenado);

        Local localAlmacenado = repositorioLocal.guardar(local);

        Sucursal sucursal = new Sucursal();
        sucursal.setLocal(localAlmacenado);
        sucursal.setNombre("Sucursal de prueba");
        sucursal.setAceptaReservas(true);
        sucursal.setEncargado(encargadoAlmacenado1);
        sucursal.setCapacidad(1L);

        Sucursal sucursal2 = new Sucursal();
        sucursal2.setLocal(localAlmacenado);
        sucursal2.setNombre("Sucursal de prueba 2");
        sucursal2.setAceptaReservas(true);
        sucursal2.setEncargado(encargadoAlmacenado2);
        sucursal2.setCapacidad(1L);

        Sucursal sucursal3 = new Sucursal();
        sucursal3.setLocal(localAlmacenado);
        sucursal3.setNombre("Sucursal de prueba 3");
        sucursal3.setAceptaReservas(true);
        sucursal3.setEncargado(encargadoAlmacenado3);
        sucursal3.setCapacidad(1L);

        UsuarioDueno usuario2 = new UsuarioDueno();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("usuarioPrueba2@hotmail.com");
        usuario2.setRol(RolUsuario.DUENIO);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        UsuarioDueno usuarioAlmacenado2 = (UsuarioDueno) repositorioUsuario.guardar(usuario2);

        UsuarioEncargado encargado4 = new UsuarioEncargado();
        encargado4.setUsername("encargado4");
        encargado4.setEmail("encargado4@hotmail.com");
        encargado4.setNombre("encargado4");
        encargado4.setRol(RolUsuario.ENCARGADO);
        encargado4.setCognitoId("cognito-encargado-4");
        UsuarioEncargado encargadoAlmacenado4 = (UsuarioEncargado) repositorioUsuario.guardar(encargado4);

        Local local2 = new Local();
        local2.setNombre("Local de prueba");
        local2.setDuenio(usuarioAlmacenado2);

        Local localAlmacenado2 = repositorioLocal.guardar(local2);

        Sucursal sucursal4 = new Sucursal();
        sucursal4.setLocal(localAlmacenado2);
        sucursal4.setNombre("Sucursal de prueba 4");
        sucursal4.setAceptaReservas(true);
        sucursal4.setEncargado(encargadoAlmacenado4);
        sucursal4.setCapacidad(1L);

        repositorioSucursal.guardar(sucursal);
        repositorioSucursal.guardar(sucursal2);
        repositorioSucursal.guardar(sucursal3);
        repositorioSucursal.guardar(sucursal4);

        List<Sucursal> sucursales = repositorioSucursal.obtenerPorLocal(localAlmacenado);

        assertNotNull(sucursales);
        assertEquals(3, sucursales.size());
    }

    @Test
    public void testQueAlModificarUnaSucursalLosCambiosSePersistanCorrectamente() {
        UsuarioDueno usuario = new UsuarioDueno();
        usuario.setUsername("cliente1");
        usuario.setEmail("usuarioPrueba@hotmail.com");
        usuario.setRol(RolUsuario.DUENIO);
        usuario.setCognitoId("id-simulado-cognito-12345");
        usuario.setNombre("Nombre-cliente-1");

        UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);

        UsuarioEncargado usuarioEncargado = new UsuarioEncargado();
        usuarioEncargado.setUsername("encargado");
        usuarioEncargado.setEmail("encargadoPrueba@hotmail.com");
        usuarioEncargado.setRol(RolUsuario.ENCARGADO);
        usuarioEncargado.setCognitoId("id-simulado-cognito-12345-encargado");
        usuarioEncargado.setNombre("Nombre-encargado-1");

        UsuarioEncargado usuarioEncargadoAlmacenado = (UsuarioEncargado) repositorioUsuario.guardar(usuarioEncargado);

        Local local = new Local();
        local.setNombre("Local de prueba");
        local.setDuenio(usuarioAlmacenado);

        Local localAlmacenado = repositorioLocal.guardar(local);

        Sucursal sucursal = new Sucursal();
        sucursal.setLocal(localAlmacenado);
        sucursal.setNombre("Sucursal de prueba");
        sucursal.setAceptaReservas(true);
        sucursal.setEncargado(usuarioEncargadoAlmacenado);
        sucursal.setCapacidad(1L);

        Sucursal sucursalAlmacenada = repositorioSucursal.guardar(sucursal);

        sucursalAlmacenada.setNombre("Sucursal de prueba MODIFICADO");

        Sucursal sucursalModificada = repositorioSucursal.modificar(sucursalAlmacenada);

        assertNotNull(sucursalModificada);
        assertEquals("Sucursal de prueba MODIFICADO", sucursalModificada.getNombre());
        assertEquals(sucursalAlmacenada.getId(), sucursalModificada.getId());
    }

    @Test
    public void testQueAlAlmacenarUnaSucursalSeAlmaceneCorrectamente(){
       UsuarioDueno usuario = new UsuarioDueno();
       usuario.setUsername("cliente1");
       usuario.setEmail("usuarioPrueba@hotmail.com");
       usuario.setRol(RolUsuario.DUENIO);
       usuario.setCognitoId("id-simulado-cognito-12345");
       usuario.setNombre("Nombre-cliente-1");

       UsuarioDueno usuarioAlmacenado = (UsuarioDueno) repositorioUsuario.guardar(usuario);

       UsuarioEncargado usuarioEncargado = new UsuarioEncargado();
       usuarioEncargado.setUsername("encargado");
       usuarioEncargado.setEmail("encargadoPrueba@hotmail.com");
       usuarioEncargado.setRol(RolUsuario.ENCARGADO);
       usuarioEncargado.setCognitoId("id-simulado-cognito-12345-encargado");
       usuarioEncargado.setNombre("Nombre-encargado-1");

       UsuarioEncargado usuarioEncargadoAlmacenado = (UsuarioEncargado) repositorioUsuario.guardar(usuarioEncargado);

       Local local = new Local();
       local.setNombre("Local de prueba");
       local.setDuenio(usuarioAlmacenado);

       Local localAlmacenado = repositorioLocal.guardar(local);

       Sucursal sucursal = new Sucursal();
       sucursal.setLocal(localAlmacenado);
       sucursal.setNombre("Sucursal de prueba");
       sucursal.setAceptaReservas(true);
       sucursal.setEncargado(usuarioEncargadoAlmacenado);
       sucursal.setCapacidad(1L);

       Sucursal sucursalAlmacenada = repositorioSucursal.guardar(sucursal);

       assertNotNull(sucursalAlmacenada);
       assertEquals("Sucursal de prueba", sucursalAlmacenada.getNombre());
       assertTrue(sucursalAlmacenada.getAceptaReservas());
       assertEquals(1L, sucursalAlmacenada.getCapacidad());
   }
}
