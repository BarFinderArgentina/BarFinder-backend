package com.tallerwebi.reserva;

import java.util.List;

/**
 * Puerto del servicio de negocio del dominio Reserva.
 */
public interface ServicioReserva {

    Reserva crearReserva(Reserva reserva);

    Reserva buscarPorId(Long id);

    List<Reserva> listarTodas();

    Reserva modificarReserva(Long id, Reserva reserva);

    void cancelarReserva(Long id);
}
