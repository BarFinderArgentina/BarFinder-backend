package com.tallerwebi.item;

import com.tallerwebi.local.*;
import com.tallerwebi.usuario.*;
import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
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

    private Dueno crearDueno(String email, String cognitoId) {
        return Dueno.builder()
                .email(email)
                .cognitoId(cognitoId)
                .nombreCompleto("Dueno Test")
                .activo(true)
                .build();
    }

    @Test
    public void testQueAlListarLosItemsDeUnLocalSinItemsMeDevuelvaUnaListaVacia() {
        Dueno usuarioAlmacenado = (Dueno) repositorioUsuario.guardar(crearDueno("dueno1@test.com", "cog-1"));
        Local local1 = repositorioLocal.guardar(Local.builder().nombre("Local 1").dueno(usuarioAlmacenado).build());

        Dueno usuarioAlmacenado2 = (Dueno) repositorioUsuario.guardar(crearDueno("dueno2@test.com", "cog-2"));
        Local local2 = repositorioLocal.guardar(Local.builder().nombre("Local 2").dueno(usuarioAlmacenado2).build());

        Item item1 = Item.builder().nombre("Item 1").local(local1).descripcion("Desc 1").build();
        repositorioItem.guardar(item1);

        List<Item> itemsLocal2 = repositorioItem.listarPorLocal(local2);

        assertNotNull(itemsLocal2);
        assertTrue(itemsLocal2.isEmpty(), "Se esperaba una lista vacía de items para el local sin items");
    }

    @Test
    public void testQueAlListarLosItemsDeUnLocalMeDevuelvaSoloLosItemsDeEseLocal() {
        Dueno usuario1 = (Dueno) repositorioUsuario.guardar(crearDueno("dueno1@test.com", "cog-1"));
        Local local1 = repositorioLocal.guardar(Local.builder().nombre("Local 1").dueno(usuario1).build());

        Dueno usuario2 = (Dueno) repositorioUsuario.guardar(crearDueno("dueno2@test.com", "cog-2"));
        Local local2 = repositorioLocal.guardar(Local.builder().nombre("Local 2").dueno(usuario2).build());

        repositorioItem.guardar(Item.builder().nombre("Item 1").local(local1).build());
        repositorioItem.guardar(Item.builder().nombre("Item 2").local(local1).build());
        repositorioItem.guardar(Item.builder().nombre("Item 3").local(local2).build());

        List<Item> itemsLocal1 = repositorioItem.listarPorLocal(local1);
        List<Item> itemsLocal2 = repositorioItem.listarPorLocal(local2);

        assertEquals(2, itemsLocal1.size());
        assertEquals(1, itemsLocal2.size());
    }

    @Test
    public void testQueAlBuscarUnItemPorIdMeDevuelvaElItemCorrecto() {
        Dueno usuario = (Dueno) repositorioUsuario.guardar(crearDueno("dueno@test.com", "cog-1"));
        Local local = repositorioLocal.guardar(Local.builder().nombre("Local 1").dueno(usuario).build());

        Item item = Item.builder().nombre("Pinta APA").local(local).build();
        Item persistido = repositorioItem.guardar(item);

        Item buscado = repositorioItem.buscarPorId(persistido.getId());
        assertNotNull(buscado);
        assertEquals("Pinta APA", buscado.getNombre());
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnItemSinNombre() {
        Dueno usuario = (Dueno) repositorioUsuario.guardar(crearDueno("dueno@test.com", "cog-1"));
        Local local = repositorioLocal.guardar(Local.builder().nombre("Local 1").dueno(usuario).build());

        Item item = new Item();
        item.setLocal(local);

        assertThrows(PropertyValueException.class, () -> {
            repositorioItem.guardar(item);
            entityManager.flush();
        });
    }

    @Test
    public void testQueAlModificarLosDatosDeUnItemSeModifiquenCorrectamente() {
        Dueno usuario = (Dueno) repositorioUsuario.guardar(crearDueno("dueno@test.com", "cog-1"));
        Local local = repositorioLocal.guardar(Local.builder().nombre("Local 1").dueno(usuario).build());

        Item item = Item.builder().nombre("Pinta APA").local(local).build();
        Item persistido = repositorioItem.guardar(item);

        persistido.setNombre("Pinta IPA");
        Item modificado = repositorioItem.modificar(persistido);

        assertEquals("Pinta IPA", modificado.getNombre());
    }
}
