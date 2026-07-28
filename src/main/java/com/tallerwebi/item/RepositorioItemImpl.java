package com.tallerwebi.item;

import com.tallerwebi.local.Local;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Implementación JPA del repositorio de ítems del catálogo maestro.
 */
@Repository("repositorioItem")
public class RepositorioItemImpl implements RepositorioItem {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Item guardar(Item item) {
        entityManager.persist(item);
        return item;
    }

    @Override
    public List<Item> listarPorLocal(Local local) {
        return entityManager.createQuery("FROM Item WHERE local = :local", Item.class)
                .setParameter("local", local)
                .getResultList();
    }

    @Override
    public Item buscarPorId(UUID itemId) {
        return entityManager.find(Item.class, itemId);
    }

    @Override
    public Item modificar(Item item) {
        return entityManager.merge(item);
    }
}
