package com.tallerwebi.reserva;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementación del servicio de negocio para el dominio Reserva.
 */
@Service("servicioReserva")
@Transactional
public class ServicioReservaImpl implements ServicioReserva {

    private final RepositorioReserva repositorioReserva;

    @Autowired
    public ServicioReservaImpl(RepositorioReserva repositorioReserva) {
        this.repositorioReserva = repositorioReserva;
    }

    @Override
    public Reserva crearReserva(Reserva reserva) {
        return repositorioReserva.guardar(reserva);
    }

    @Override
    public Reserva buscarPorId(Long id) {
        return repositorioReserva.buscarPorId(id);
    }

    @Override
    public List<Reserva> listarTodas() {
        return repositorioReserva.listarTodas();
    }

    @Override
    public Reserva modificarReserva(Long id, Reserva reserva) {
        Reserva existente = repositorioReserva.buscarPorId(id);
        if (existente == null) {
            throw new RuntimeException("La reserva con id " + id + " no existe.");
        }
        return repositorioReserva.modificar(reserva);
    }

    @Override
    public void cancelarReserva(Long id) {
        repositorioReserva.eliminar(id);
    }
}
