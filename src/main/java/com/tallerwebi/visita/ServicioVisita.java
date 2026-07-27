package com.tallerwebi.visita;

import java.util.List;

/**
 * Puerto del servicio de negocio del dominio Visita.
 */
public interface ServicioVisita {

    Visita registrarVisita(Visita visita);

    Visita buscarPorId(Long id);

    List<Visita> listarTodas();

    Visita modificarVisita(Long id, Visita visita);

    void eliminarVisita(Long id);
}
