package com.tallerwebi.reserva;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Implementación JPA del repositorio de Reservas.
 */
@Repository("repositorioReserva")
public class RepositorioReservaImpl implements RepositorioReserva {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Reserva guardar(Reserva reserva) {
        entityManager.persist(reserva);
        return reserva;
    }

    @Override
    public Reserva buscarPorId(Long id) {
        return entityManager.find(Reserva.class, id);
    }

    @Override
    public List<Reserva> listarTodas() {
        return entityManager.createQuery("FROM Reserva", Reserva.class).getResultList();
    }

    @Override
    public Reserva modificar(Reserva reserva) {
        return entityManager.merge(reserva);
    }

    @Override
    public void eliminar(Long id) {
        Reserva reserva = buscarPorId(id);
        if (reserva != null) {
            entityManager.remove(reserva);
        }
    }
}
