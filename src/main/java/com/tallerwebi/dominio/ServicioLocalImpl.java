package com.tallerwebi.dominio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

@Service("servicioLocal")
@Transactional
public class ServicioLocalImpl implements ServicioLocal {

    private final RepositorioLocal repositorioLocal;
    private final RepositorioUsuario repositorioUsuario;

    @Autowired
    public ServicioLocalImpl(RepositorioLocal repositorioLocal, RepositorioUsuario repositorioUsuario) {
        this.repositorioLocal = repositorioLocal;
        this.repositorioUsuario = repositorioUsuario;
    }

    @Override
    public void vincularLocalADueno(String nombreLocal, String emailDueno) {
        // 1. Traemos al dueño
        Usuario usuario = repositorioUsuario.buscarPorEmail(emailDueno);

        // Verificamos si realmente es una instancia de UsuarioDueno
        if (!(usuario instanceof UsuarioDueno)) {
            throw new RuntimeException("Acceso Denegado: Esta acción es exclusiva para perfiles de Dueños de Locales.");
        }
        // Ahora sí es seguro castearlo
        UsuarioDueno dueno = (UsuarioDueno) usuario;

        // 2. Instanciamos tu entidad Local
        Local nuevoLocal = new Local();
        nuevoLocal.setNombre(nombreLocal);
        nuevoLocal.setDuenio(dueno);
        nuevoLocal.setActivo(true); // Para que pase los filtros @Where de tu entidad

        // 3. Guardamos el local
        repositorioLocal.guardar(nuevoLocal);

        // 4. Se lo asignamos al dueño para completar el mapeo
        dueno.setLocal(nuevoLocal);

        // (Al ser @Transactional, Hibernate actualizará la base de datos automáticamente al finalizar el método)
    }
}