package com.tallerwebi.visita;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Implementación JPA del repositorio de Visitas.
 */
@Repository("repositorioVisita")
public class RepositorioVisitaImpl implements RepositorioVisita {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Visita guardar(Visita visita) {
        entityManager.persist(visita);
        return visita;
    }

    @Override
    public Visita buscarPorId(Long id) {
        return entityManager.find(Visita.class, id);
    }

    @Override
    public List<Visita> listarTodas() {
        return entityManager.createQuery("FROM Visita", Visita.class).getResultList();
    }

    @Override
    public Visita modificar(Visita visita) {
        return entityManager.merge(visita);
    }

    @Override
    public void eliminar(Long id) {
        Visita visita = buscarPorId(id);
        if (visita != null) {
            entityManager.remove(visita);
        }
    }
}
