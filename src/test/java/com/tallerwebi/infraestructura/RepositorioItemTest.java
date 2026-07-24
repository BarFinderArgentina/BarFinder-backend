package com.tallerwebi.infraestructura;

import com.tallerwebi.item.*;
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
@Import({RepositorioItemImpl.class, RepositorioUsuarioImpl.class, RepositorioLocalImpl.class})
public class RepositorioItemTest {

    @Autowired
    private RepositorioItem repositorioItem;

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    @Autowired
    private RepositorioLocal repositorioLocal;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void testQueAlListarLosItemsDeUnLocalSinItemsMeDevuelvaUnaListaVacia() {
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        Item item2 = new Item();
        item2.setNombre("Item de prueba 1");
        item2.setClasificacionItem(ClasificacionItem.CELIACO);
        item2.setTipoItem(TipoItem.BEBIDA);
        item2.setNombreGeneral(NombreGeneral.BEBIDA);
        item2.setLocal(localAlmacenado);
        item2.setDescripcion("Item de prueba 1");

        UsuarioDueno usuario2 = new UsuarioDueno();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("usuarioPrueba2@hotmail.com");
        usuario2.setRol(RolUsuario.DUENIO);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        UsuarioDueno usuarioAlmacenado2 = (UsuarioDueno) repositorioUsuario.guardar(usuario2);

        Local local2 = new Local();
        local2.setNombre("Local de prueba 2");
        local2.setDuenio(usuarioAlmacenado2);

        Local localAlmacenado2 = repositorioLocal.guardar(local2);

        List<Item> itemsLocal2 = repositorioItem.listarPorLocal(localAlmacenado2);

        assertNotNull(itemsLocal2);
        assertTrue(itemsLocal2.isEmpty(), "Se esperaba una lista vacía de items para el local sin items");
    }

    @Test
    public void testQueAlListarLosItemsDeUnLocalMeDevuelvaSoloLosItemsDeEseLocal() {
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        Item item2 = new Item();
        item2.setNombre("Item de prueba 1");
        item2.setClasificacionItem(ClasificacionItem.CELIACO);
        item2.setTipoItem(TipoItem.BEBIDA);
        item2.setNombreGeneral(NombreGeneral.BEBIDA);
        item2.setLocal(localAlmacenado);
        item2.setDescripcion("Item de prueba 1");

        UsuarioDueno usuario2 = new UsuarioDueno();
        usuario2.setUsername("cliente2");
        usuario2.setEmail("usuarioPrueba2@hotmail.com");
        usuario2.setRol(RolUsuario.DUENIO);
        usuario2.setCognitoId("id-simulado-cognito-123452");
        usuario2.setNombre("Nombre-cliente-2");

        UsuarioDueno usuarioAlmacenado2 = (UsuarioDueno) repositorioUsuario.guardar(usuario2);

        Local local2 = new Local();
        local2.setNombre("Local de prueba 2");
        local2.setDuenio(usuarioAlmacenado2);

        Local localAlmacenado2 = repositorioLocal.guardar(local2);

        Item item3 = new Item();
        item3.setNombre("Item de prueba 3");
        item3.setClasificacionItem(ClasificacionItem.CELIACO);
        item3.setTipoItem(TipoItem.BEBIDA);
        item3.setNombreGeneral(NombreGeneral.BEBIDA);
        item3.setLocal(localAlmacenado2);
        item3.setDescripcion("Item de prueba 3");

        Item item4= new Item();
        item4.setNombre("Item de prueba 4");
        item4.setClasificacionItem(ClasificacionItem.CELIACO);
        item4.setTipoItem(TipoItem.BEBIDA);
        item4.setNombreGeneral(NombreGeneral.BEBIDA);
        item4.setLocal(localAlmacenado2);
        item4.setDescripcion("Item de prueba 4");

        Item item31= new Item();
        item31.setNombre("Item de prueba 3");
        item31.setClasificacionItem(ClasificacionItem.CELIACO);
        item31.setTipoItem(TipoItem.BEBIDA);
        item31.setNombreGeneral(NombreGeneral.BEBIDA);
        item31.setLocal(localAlmacenado2);
        item31.setDescripcion("Item de prueba 3");

        Item item41= new Item();
        item41.setNombre("Item de prueba 4");
        item41.setClasificacionItem(ClasificacionItem.CELIACO);
        item41.setTipoItem(TipoItem.BEBIDA);
        item41.setNombreGeneral(NombreGeneral.BEBIDA);
        item41.setLocal(localAlmacenado2);
        item41.setDescripcion("Item de prueba 4");

        repositorioItem.guardar(item);
        repositorioItem.guardar(item2);
        repositorioItem.guardar(item3);
        repositorioItem.guardar(item4);
        repositorioItem.guardar(item31);
        repositorioItem.guardar(item41);

        List<Item> itemsLocal1 = repositorioItem.listarPorLocal(localAlmacenado);
        List<Item> itemsLocal2 = repositorioItem.listarPorLocal(localAlmacenado2);

        assertNotNull(itemsLocal1);
        assertNotNull(itemsLocal2);
        assertEquals(2, itemsLocal1.size());
        assertEquals(4, itemsLocal2.size());
    }

    @Test
    public void testQueAlBuscarUnItemPorIdMeDevuelvaElItemCorrecto() {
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        Item item2 = new Item();
        item2.setNombre("Item de prueba 1");
        item2.setClasificacionItem(ClasificacionItem.CELIACO);
        item2.setTipoItem(TipoItem.BEBIDA);
        item2.setNombreGeneral(NombreGeneral.BEBIDA);
        item2.setLocal(localAlmacenado);
        item2.setDescripcion("Item de prueba 1");

        Item itemPersistido1 = repositorioItem.guardar(item);
        Item itemPersistido2 = repositorioItem.guardar(item2);

        Item itemBuscado1 = repositorioItem.buscarPorId(itemPersistido1.getId());
        Item itemBuscado2 = repositorioItem.buscarPorId(itemPersistido2.getId());

        assertNotNull(itemPersistido1);
        assertNotNull(itemPersistido2);
        assertEquals("Item de prueba", itemBuscado1.getNombre());
        assertEquals("Item de prueba 1", itemBuscado2.getNombre());
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnItemSinNombre(){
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

        Item item = new Item();
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        assertThrows(PropertyValueException.class, () -> {
            repositorioItem.guardar(item);
            entityManager.flush();
        }, "Se esperaba que fallara porque el nombre es nulo");
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnItemSinDescripcion(){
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);

        assertThrows(PropertyValueException.class, () -> {
            repositorioItem.guardar(item);
            entityManager.flush();
        }, "Se esperaba que fallara porque la descripción es nula");
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnItemSinNombreGeneral(){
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        assertThrows(PropertyValueException.class, () -> {
            repositorioItem.guardar(item);
            entityManager.flush();
        }, "Se esperaba que fallara porque la descripción es nula");
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnItemSinClasificacionItem(){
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        assertThrows(PropertyValueException.class, () -> {
            repositorioItem.guardar(item);
            entityManager.flush();
        }, "Se esperaba que fallara porque la descripción es nula");
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnItemSinTipoItem(){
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        assertThrows(PropertyValueException.class, () -> {
            repositorioItem.guardar(item);
            entityManager.flush();
        }, "Se esperaba que fallara porque la descripción es nula");
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnItemSinLocal(){
        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setDescripcion("Item de prueba");

        assertThrows(PropertyValueException.class, () -> {
            repositorioItem.guardar(item);
            entityManager.flush();
        }, "Se esperaba que fallara porque la descripción es nula");
    }

    @Test
    public void testQueAlModificarLosDatosDeUnItemSeModifiquenCorrectamente() {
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        Item itemPersistido = repositorioItem.guardar(item);

        itemPersistido.setNombre("Item de prueba MODIFICADO");

        Item itemModificado = repositorioItem.modificar(itemPersistido);

        Item itemBuscado = repositorioItem.buscarPorId(itemPersistido.getId());

        assertNotNull(itemModificado);
        assertEquals("Item de prueba MODIFICADO", itemModificado.getNombre());
        assertEquals(itemPersistido.getId(), itemModificado.getId());
        assertEquals("Item de prueba MODIFICADO", itemBuscado.getNombre());
    }

    @Test
    public void testQueAlAlmacenarUnItemSeAlmaceneCorrectamente(){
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

        Item item = new Item();
        item.setNombre("Item de prueba");
        item.setClasificacionItem(ClasificacionItem.CELIACO);
        item.setTipoItem(TipoItem.BEBIDA);
        item.setNombreGeneral(NombreGeneral.BEBIDA);
        item.setLocal(localAlmacenado);
        item.setDescripcion("Item de prueba");

        Item itemPersistido = repositorioItem.guardar(item);

        assertNotNull(itemPersistido);
        assertEquals("Item de prueba", itemPersistido.getNombre());
        assertEquals(localAlmacenado.getId(), itemPersistido.getLocal().getId());
        assertEquals("Item de prueba", itemPersistido.getDescripcion());
        assertEquals(local, itemPersistido.getLocal());

    }
}
