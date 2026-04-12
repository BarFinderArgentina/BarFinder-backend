package com.tallerwebi.infraestructura;

import com.tallerwebi.dominio.Item;
import com.tallerwebi.dominio.Local;
import com.tallerwebi.dominio.RepositorioItem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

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
        // HQL puro: Traemos todos los items asociados a la entidad Local que pasamos por parámetro
        return entityManager.createQuery("FROM Item WHERE local = :local", Item.class)
                .setParameter("local", local)
                .getResultList();
    }

    @Override
    public Item buscarPorId(Long itemId) {
        return entityManager.find(Item.class, itemId);
    }

    @Override
    public Item modificar(Item item) {
        return entityManager.merge(item);
    }

}
