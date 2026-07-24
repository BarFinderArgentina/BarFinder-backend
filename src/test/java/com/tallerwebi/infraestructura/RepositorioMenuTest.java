package com.tallerwebi.infraestructura;

import com.tallerwebi.item.*;
import com.tallerwebi.sucursal.*;
import com.tallerwebi.local.*;
import com.tallerwebi.usuario.*;
import com.tallerwebi.shared.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;
import java.util.List;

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

    // Usamos @BeforeEach para armar el escenario base una sola vez por test
    // y no repetir 30 líneas de código en cada prueba.
    @BeforeEach
    public void prepararDatosBase() {
        // 1. Creamos al dueño y su local
        UsuarioDueno dueno = new UsuarioDueno();
        dueno.setNombre("dueno");
        dueno.setUsername("duenoTest");
        dueno.setEmail("dueno@test.com");
        dueno.setRol(RolUsuario.DUENIO);
        dueno.setCognitoId("cognito-dueno-1");
        repositorioUsuario.guardar(dueno);

        Local local = new Local();
        local.setNombre("Local Menu Test");
        local.setDuenio(dueno);
        repositorioLocal.guardar(local);

        // 2. Creamos al encargado y la sucursal
        UsuarioEncargado encargado = new UsuarioEncargado();
        encargado.setNombre("encargado");
        encargado.setUsername("encargadoTest");
        encargado.setEmail("encargado@test.com");
        encargado.setRol(RolUsuario.ENCARGADO);
        encargado.setCognitoId("cognito-encargado-1");
        repositorioUsuario.guardar(encargado);

        sucursalBase = new Sucursal();
        sucursalBase.setNombre("Sucursal Centro");
        sucursalBase.setAceptaReservas(true);
        sucursalBase.setCapacidad(50L);
        sucursalBase.setEncargado(encargado);
        sucursalBase.setLocal(local);
        repositorioSucursal.guardar(sucursalBase);

        // 3. Creamos el Item en el Catálogo Maestro
        itemBase = new Item();
        itemBase.setNombre("Pinta APA");
        itemBase.setDescripcion("Cerveza artesanal APA");
        itemBase.setTipoItem(TipoItem.BEBIDA);
        itemBase.setNombreGeneral(NombreGeneral.BEBIDA);
        itemBase.setClasificacionItem(ClasificacionItem.VEGANO);
        itemBase.setLocal(local);
        repositorioItem.guardar(itemBase);

        entityManager.flush(); // Aseguramos que todo baje a la BD en memoria
    }

    @Test
    public void testQuePermitaGuardarUnNuevoItemMenuSucursalYLeAsigneId() {
        ItemMenuSucursal itemMenu = new ItemMenuSucursal();
        itemMenu.setSucursal(sucursalBase);
        itemMenu.setItem(itemBase);
        itemMenu.setPrecio(2500.0);
        itemMenu.setActivo(true);
        itemMenu.setPromedio(0.0);

        repositorioMenu.guardarOActualizar(itemMenu);

        assertNotNull(itemMenu.getId(), "El ID no debe ser nulo luego de guardar");
    }

    @Test
    public void testQuePermitaActualizarElPrecioDeUnItemMenuSucursalExistente() {
        // Guardamos uno inicial
        ItemMenuSucursal itemMenu = new ItemMenuSucursal();
        itemMenu.setSucursal(sucursalBase);
        itemMenu.setItem(itemBase);
        itemMenu.setPrecio(2500.0);
        itemMenu.setActivo(true);
        itemMenu.setPromedio(0.0);
        repositorioMenu.guardarOActualizar(itemMenu);
        Long idGenerado = itemMenu.getId();

        // Le cambiamos el precio y actualizamos
        itemMenu.setPrecio(3000.0);
        repositorioMenu.guardarOActualizar(itemMenu);

        // Lo buscamos directo con EntityManager para verificar que el cambio persistió
        ItemMenuSucursal itemActualizado = entityManager.find(ItemMenuSucursal.class, idGenerado);
        assertEquals(3000.0, itemActualizado.getPrecio(), "El precio debería haberse actualizado");
    }

    @Test
    public void testQueAlBuscarPorSucursalYItemExistenteDevuelvaElItemMenuCorrecto() {
        ItemMenuSucursal itemMenu = new ItemMenuSucursal();
        itemMenu.setSucursal(sucursalBase);
        itemMenu.setItem(itemBase);
        itemMenu.setPrecio(1500.0);
        itemMenu.setActivo(true);
        itemMenu.setPromedio(4.5);
        entityManager.persist(itemMenu);

        ItemMenuSucursal encontrado = repositorioMenu.buscarPorSucursalYItem(sucursalBase.getId(), itemBase.getId());

        assertNotNull(encontrado);
        assertEquals(1500.0, encontrado.getPrecio());
    }

    @Test
    public void testQueAlBuscarPorSucursalYItemInexistenteDevuelvaNull() {
        // No guardamos el cruce (ItemMenuSucursal), por lo que no existe en la BD
        ItemMenuSucursal encontrado = repositorioMenu.buscarPorSucursalYItem(sucursalBase.getId(), itemBase.getId());

        assertNull(encontrado, "Debería devolver null si el ítem no fue activado en esa sucursal");
    }

    @Test
    public void testQueAlBuscarPorSucursalDevuelvaLaListaDeItemsActivosEnEsaSucursal() {
        // Agregamos un segundo ítem al catálogo maestro
        Item itemBase2 = new Item();
        itemBase2.setNombre("Papas Fritas");
        itemBase2.setDescripcion("Papas clásicas");
        itemBase2.setTipoItem(TipoItem.COMIDA);
        itemBase2.setNombreGeneral(NombreGeneral.EMPANADA);
        itemBase2.setClasificacionItem(ClasificacionItem.VEGANO);
        itemBase2.setLocal(sucursalBase.getLocal());
        entityManager.persist(itemBase2);

        // Activamos los dos ítems en la sucursal
        ItemMenuSucursal menu1 = new ItemMenuSucursal();
        menu1.setSucursal(sucursalBase);
        menu1.setItem(itemBase);
        menu1.setPrecio(2000.0);
        menu1.setActivo(true);
        menu1.setPromedio(0.0);
        entityManager.persist(menu1);

        ItemMenuSucursal menu2 = new ItemMenuSucursal();
        menu2.setSucursal(sucursalBase);
        menu2.setItem(itemBase2);
        menu2.setPrecio(3500.0);
        menu2.setActivo(true);
        menu2.setPromedio(0.0);
        entityManager.persist(menu2);

        // Ejecución
        List<ItemMenuSucursal> itemsSucursal = repositorioMenu.buscarPorSucursal(sucursalBase.getId());

        // Validación
        assertNotNull(itemsSucursal);
        assertEquals(2, itemsSucursal.size(), "Debería encontrar los 2 ítems que agregamos a la sucursal");
    }
}