package com.tallerwebi.local;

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
@Import({RepositorioLocalImpl.class, RepositorioUsuarioImpl.class})
public class RepositorioLocalTest {

    @Autowired
    private RepositorioLocal repositorioLocal;

    @Autowired
    private RepositorioUsuario repositorioUsuario;

    @Autowired
    private EntityManager entityManager;

    private Dueno crearDueno(String email, String cognitoId, String nombre) {
        return Dueno.builder()
                .email(email)
                .cognitoId(cognitoId)
                .nombreCompleto(nombre)
                .activo(true)
                .build();
    }

    @Test
    public void queAlAlmacenar3LocalesAlBuscarTodosSeObtenganLos3Locales() {
        Dueno usuario1 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba1@hotmail.com", "cognito-1", "Dueno 1"));
        Dueno usuario2 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba2@hotmail.com", "cognito-2", "Dueno 2"));
        Dueno usuario3 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba3@hotmail.com", "cognito-3", "Dueno 3"));

        Local local1 = Local.builder().nombre("Local Prueba 1").dueno(usuario1).build();
        Local local2 = Local.builder().nombre("Local Prueba 2").dueno(usuario2).build();
        Local local3 = Local.builder().nombre("Local Prueba 3").dueno(usuario3).build();

        repositorioLocal.guardar(local1);
        repositorioLocal.guardar(local2);
        repositorioLocal.guardar(local3);

        List<Local> localesEncontrados = repositorioLocal.obtenerTodos();

        assertNotNull(localesEncontrados);
        assertEquals(3, localesEncontrados.size());
    }

    @Test
    public void queAlModificarLosDatosDeUnLocalAlBuscarPorIdSeObtenganLosDatosModificados() {
        Dueno usuario = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba@hotmail.com", "cognito-1", "Dueno 1"));

        Local local = Local.builder().nombre("Local Prueba").dueno(usuario).build();
        Local localAlmacenado = repositorioLocal.guardar(local);

        localAlmacenado.setNombre("Local Prueba Modificado");
        Local localModificado = repositorioLocal.modificar(localAlmacenado);

        Local localEncontrado = repositorioLocal.buscarPorId(localModificado.getId());

        assertNotNull(localEncontrado);
        assertEquals(localAlmacenado.getId(), localModificado.getId());
        assertEquals("Local Prueba Modificado", localEncontrado.getNombre());
    }

    @Test
    public void queAlAlmacenar3LocalesAlBuscarPorIdSeObtengaElLocalCorrecto() {
        Dueno usuario1 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba1@hotmail.com", "cognito-1", "Dueno 1"));
        Dueno usuario2 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba2@hotmail.com", "cognito-2", "Dueno 2"));
        Dueno usuario3 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba3@hotmail.com", "cognito-3", "Dueno 3"));

        Local local1 = Local.builder().nombre("Local Prueba 1").dueno(usuario1).build();
        Local local2 = Local.builder().nombre("Local Prueba 2").dueno(usuario2).build();
        Local local3 = Local.builder().nombre("Local Prueba 3").dueno(usuario3).build();

        repositorioLocal.guardar(local1);
        Local localAlmacenado2 = repositorioLocal.guardar(local2);
        repositorioLocal.guardar(local3);

        Local localEncontrado = repositorioLocal.buscarPorId(localAlmacenado2.getId());

        assertNotNull(localEncontrado);
        assertEquals(localAlmacenado2.getId(), localEncontrado.getId());
        assertEquals(localAlmacenado2.getNombre(), localEncontrado.getNombre());
        assertEquals(localAlmacenado2.getDueno().getId(), localEncontrado.getDueno().getId());
    }

    @Test
    public void queAlAlmacenar3LocalesAlBuscarPorDuenioSeObtengaElLocalCorrecto() {
        Dueno usuario1 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba1@hotmail.com", "cognito-1", "Dueno 1"));
        Dueno usuario2 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba2@hotmail.com", "cognito-2", "Dueno 2"));

        Local local1 = Local.builder().nombre("Local Prueba 1").dueno(usuario1).build();
        Local local2 = Local.builder().nombre("Local Prueba 2").dueno(usuario2).build();

        repositorioLocal.guardar(local1);
        repositorioLocal.guardar(local2);

        Local localEncontrado = repositorioLocal.buscarPorDuenio(usuario1);

        assertNotNull(localEncontrado);
        assertEquals(local1.getId(), localEncontrado.getId());
        assertEquals(local1.getNombre(), localEncontrado.getNombre());
        assertEquals(local1.getDueno().getId(), localEncontrado.getDueno().getId());
    }

    @Test
    public void queAlAlmacenar3LocalesAlBuscarPorNombreSeObtengaElLocalCorrecto() {
        Dueno usuario1 = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba1@hotmail.com", "cognito-1", "Dueno 1"));

        Local local1 = Local.builder().nombre("Local Prueba 1").dueno(usuario1).build();
        repositorioLocal.guardar(local1);

        Local localEncontrado = repositorioLocal.buscarPorNombre("Local Prueba 1");

        assertNotNull(localEncontrado);
        assertEquals(local1.getId(), localEncontrado.getId());
        assertEquals("Local Prueba 1", localEncontrado.getNombre());
    }

    @Test
    public void testQueAlAlmacenarUnLocalSeAlmaceneCorrectamente() {
        Dueno usuario = (Dueno) repositorioUsuario.guardar(crearDueno("usuarioPrueba@hotmail.com", "cognito-1", "Dueno 1"));

        Local local = Local.builder().nombre("Local Prueba").dueno(usuario).build();
        Local localAlmacenado = repositorioLocal.guardar(local);

        assertNotNull(localAlmacenado);
        assertNotNull(localAlmacenado.getId());
        assertEquals("Local Prueba", localAlmacenado.getNombre());
        assertNotNull(localAlmacenado.getDueno());
    }

    @Test
    public void queNoSePermitaAlmacenarUnLocalSinNombre() {
        Local local = new Local();

        assertThrows(PropertyValueException.class, () -> {
            repositorioLocal.guardar(local);
            entityManager.flush();
        }, "Se esperaba que fallara porque el nombre es nulo");
    }
}
