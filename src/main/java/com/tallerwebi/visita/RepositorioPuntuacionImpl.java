package com.tallerwebi.visita;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Implementación JPA del repositorio de Puntuaciones.
 */
@Repository("repositorioPuntuacion")
public class RepositorioPuntuacionImpl implements RepositorioPuntuacion {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Puntuacion guardar(Puntuacion puntuacion) {
        entityManager.persist(puntuacion);
        return puntuacion;
    }

    @Override
    public Puntuacion buscarPorId(Long id) {
        return entityManager.find(Puntuacion.class, id);
    }

    @Override
    public List<Puntuacion> listarTodas() {
        return entityManager.createQuery("FROM Puntuacion", Puntuacion.class).getResultList();
    }

    @Override
    public Puntuacion modificar(Puntuacion puntuacion) {
        return entityManager.merge(puntuacion);
    }

    @Override
    public void eliminar(Long id) {
        Puntuacion puntuacion = buscarPorId(id);
        if (puntuacion != null) {
            entityManager.remove(puntuacion);
        }
    }
}
