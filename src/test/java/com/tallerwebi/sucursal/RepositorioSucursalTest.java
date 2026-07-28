package com.tallerwebi.sucursal;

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

    private Dueno crearDueno(String email, String cognitoId) {
        return Dueno.builder()
                .email(email)
                .cognitoId(cognitoId)
                .nombreCompleto("Nombre Dueno")
                .activo(true)
                .build();
    }

    private Encargado crearEncargado(String email, String cognitoId) {
        return Encargado.builder()
                .email(email)
                .cognitoId(cognitoId)
                .nombreCompleto("Nombre Encargado")
                .activo(true)
                .build();
    }

    @Test
    public void testQueNoMePermitaAlmacenarUnaSucursalSinNombre() {
        Dueno dueno = (Dueno) repositorioUsuario.guardar(crearDueno("dueno@test.com", "cog-1"));
        Local local = repositorioLocal.guardar(Local.builder().nombre("Local 1").dueno(dueno).build());

        Sucursal sucursal = new Sucursal();
        sucursal.setLocal(local);
        sucursal.setAceptaReservas(true);

        assertThrows(PropertyValueException.class, () -> {
            repositorioSucursal.guardar(sucursal);
            entityManager.flush();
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
            entityManager.flush();
        });
    }

    @Test
    public void testQueAlmaceneYSucursalesPorLocalSeRecuperenExitosamente() {
        Dueno dueno = (Dueno) repositorioUsuario.guardar(crearDueno("dueno2@test.com", "cog-2"));
        Local local = repositorioLocal.guardar(Local.builder().nombre("Local 2").dueno(dueno).build());

        Sucursal sucursal1 = Sucursal.builder().nombre("Sucursal Central").local(local).build();
        Sucursal sucursal2 = Sucursal.builder().nombre("Sucursal Norte").local(local).build();

        repositorioSucursal.guardar(sucursal1);
        repositorioSucursal.guardar(sucursal2);

        List<Sucursal> sucursales = repositorioSucursal.obtenerPorLocal(local);
        assertEquals(2, sucursales.size());
    }

    @Test
    public void testQueBusquePorIdYEncuentreSucursal() {
        Dueno dueno = (Dueno) repositorioUsuario.guardar(crearDueno("dueno3@test.com", "cog-3"));
        Local local = repositorioLocal.guardar(Local.builder().nombre("Local 3").dueno(dueno).build());

        Sucursal sucursal = Sucursal.builder().nombre("Sucursal Centro").local(local).build();
        Sucursal guardada = repositorioSucursal.guardar(sucursal);

        Sucursal encontrada = repositorioSucursal.buscarPorId(guardada.getId());
        assertNotNull(encontrada);
        assertEquals("Sucursal Centro", encontrada.getNombre());
    }
}
