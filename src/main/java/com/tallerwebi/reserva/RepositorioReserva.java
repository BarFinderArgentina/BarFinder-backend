package com.tallerwebi.reserva;

import java.util.List;

/**
 * Puerto del repositorio del dominio Reserva.
 */
public interface RepositorioReserva {

    Reserva guardar(Reserva reserva);

    Reserva buscarPorId(Long id);

    List<Reserva> listarTodas();

    Reserva modificar(Reserva reserva);

    void eliminar(Long id);
}
