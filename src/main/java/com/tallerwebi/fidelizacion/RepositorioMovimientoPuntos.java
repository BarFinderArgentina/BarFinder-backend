package com.tallerwebi.fidelizacion;

import java.util.List;
import java.util.UUID;

/**
 * Puerto del repositorio del dominio MovimientoPuntos.
 */
public interface RepositorioMovimientoPuntos {

    MovimientoPuntos guardar(MovimientoPuntos movimiento);

    MovimientoPuntos buscarPorId(UUID id);

    List<MovimientoPuntos> listarTodas();

    List<MovimientoPuntos> listarPorCliente(UUID idCliente);

    MovimientoPuntos modificar(MovimientoPuntos movimiento);

    void eliminar(UUID id);
}
