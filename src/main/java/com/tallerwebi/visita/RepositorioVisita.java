package com.tallerwebi.visita;

import java.util.List;

/**
 * Puerto del repositorio del dominio Visita.
 */
public interface RepositorioVisita {

    Visita guardar(Visita visita);

    Visita buscarPorId(Long id);

    List<Visita> listarTodas();

    Visita modificar(Visita visita);

    void eliminar(Long id);
}
