package com.tallerwebi.fidelizacion;

import java.util.List;
import java.util.UUID;

/**
 * Puerto del repositorio del dominio Recompensa.
 */
public interface RepositorioRecompensa {

    Recompensa guardar(Recompensa recompensa);

    Recompensa buscarPorId(UUID id);

    List<Recompensa> listarTodas();

    Recompensa modificar(Recompensa recompensa);

    void eliminar(UUID id);
}
