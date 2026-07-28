package com.tallerwebi.item;

import com.tallerwebi.sucursal.*;
import com.tallerwebi.local.*;
import com.tallerwebi.usuario.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({
        RepositorioMenuImpl.class,
        RepositorioUsuarioImpl.class,
        RepositorioLocalImpl.class,
        RepositorioSucursalImpl.class,
        RepositorioItemImpl.class
})
public class RepositorioMenuTest {

    @Autowired
    private RepositorioMenu repositorioMenu;

    @Autowired
    private EntityManager entityManager;

    private Sucursal sucursalBase;
    private Item itemBase;

    @Autowired
    private RepositorioUsuarioImpl repositorioUsuario;
    @Autowired
    private RepositorioLocalImpl repositorioLocal;
    @Autowired
    private RepositorioSucursalImpl repositorioSucursal;
    @Autowired
    private RepositorioItemImpl repositorioItem;

    @BeforeEach
    public void prepararDatosBase() {
        Dueno dueno = Dueno.builder()
                .email("dueno@test.com")
                .cognitoId("cognito-dueno-1")
                .nombreCompleto("Dueno Test")
                .activo(true)
                .build();
        repositorioUsuario.guardar(dueno);

        Local local = Local.builder()
                .nombre("Local Menu Test")
                .dueno(dueno)
                .build();
        repositorioLocal.guardar(local);

        Encargado encargado = Encargado.builder()
                .email("encargado@test.com")
                .cognitoId("cognito-encargado-1")
                .nombreCompleto("Encargado Test")
                .activo(true)
                .build();
        repositorioUsuario.guardar(encargado);

        sucursalBase = Sucursal.builder()
                .nombre("Sucursal Centro")
                .aceptaReservas(true)
                .capacidad(50L)
                .encargado(encargado)
                .local(local)
                .build();
        repositorioSucursal.guardar(sucursalBase);

        itemBase = Item.builder()
                .nombre("Pinta APA")
                .descripcion("Cerveza artesanal APA")
                .tipo(TipoItem.INDIVIDUAL)
                .clasificacion(ClasificacionItem.BEBIDA)
                .local(local)
                .build();
        repositorioItem.guardar(itemBase);

        entityManager.flush();
    }

    @Test
    public void testQuePermitaGuardarUnNuevoItemMenuSucursalYLeAsigneId() {
        ItemMenuSucursal itemMenu = ItemMenuSucursal.builder()
                .sucursal(sucursalBase)
                .item(itemBase)
                .precio(2500.0)
                .disponibilidad(true)
                .activo(true)
                .promedio(0.0)
                .build();

        repositorioMenu.guardarOActualizar(itemMenu);

        assertNotNull(itemMenu.getId(), "El ID no debe ser nulo luego de guardar");
    }

    @Test
    public void testQuePermitaActualizarElPrecioDeUnItemMenuSucursalExistente() {
        ItemMenuSucursal itemMenu = ItemMenuSucursal.builder()
                .sucursal(sucursalBase)
                .item(itemBase)
                .precio(2500.0)
                .disponibilidad(true)
                .activo(true)
                .promedio(0.0)
                .build();
        repositorioMenu.guardarOActualizar(itemMenu);
        UUID idGenerado = itemMenu.getId();

        itemMenu.setPrecio(3000.0);
        repositorioMenu.guardarOActualizar(itemMenu);

        ItemMenuSucursal itemActualizado = entityManager.find(ItemMenuSucursal.class, idGenerado);
        assertEquals(3000.0, itemActualizado.getPrecio(), "El precio debería haberse actualizado");
    }

    @Test
    public void testQueAlBuscarPorSucursalYItemExistenteDevuelvaElItemMenuCorrecto() {
        ItemMenuSucursal itemMenu = ItemMenuSucursal.builder()
                .sucursal(sucursalBase)
                .item(itemBase)
                .precio(1500.0)
                .disponibilidad(true)
                .activo(true)
                .promedio(4.5)
                .build();
        entityManager.persist(itemMenu);

        ItemMenuSucursal encontrado = repositorioMenu.buscarPorSucursalYItem(sucursalBase.getId(), itemBase.getId());

        assertNotNull(encontrado);
        assertEquals(1500.0, encontrado.getPrecio());
    }

    @Test
    public void testQueAlBuscarPorSucursalYItemInexistenteDevuelvaNull() {
        ItemMenuSucursal encontrado = repositorioMenu.buscarPorSucursalYItem(sucursalBase.getId(), itemBase.getId());

        assertNull(encontrado, "Debería devolver null si el ítem no fue activado en esa sucursal");
    }
}
