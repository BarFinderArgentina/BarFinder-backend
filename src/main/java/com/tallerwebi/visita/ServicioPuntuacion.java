package com.tallerwebi.visita;

import java.util.List;

/**
 * Puerto del servicio de negocio del dominio Puntuacion.
 */
public interface ServicioPuntuacion {

    Puntuacion registrarPuntuacion(Puntuacion puntuacion);

    Puntuacion buscarPorId(Long id);

    List<Puntuacion> listarTodas();

    Puntuacion modificarPuntuacion(Long id, Puntuacion puntuacion);

    void eliminarPuntuacion(Long id);
}
