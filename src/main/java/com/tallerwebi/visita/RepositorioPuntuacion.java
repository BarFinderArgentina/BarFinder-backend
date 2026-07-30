package com.tallerwebi.visita;

import java.util.List;

/**
 * Puerto del repositorio del dominio Puntuacion.
 */
public interface RepositorioPuntuacion {

    Puntuacion guardar(Puntuacion puntuacion);

    Puntuacion buscarPorId(Long id);

    List<Puntuacion> listarTodas();

    Puntuacion modificar(Puntuacion puntuacion);

    void eliminar(Long id);

    Double calcularPromedioPorItemMenuSucursal(java.util.UUID idItemMenuSucursal);
}
