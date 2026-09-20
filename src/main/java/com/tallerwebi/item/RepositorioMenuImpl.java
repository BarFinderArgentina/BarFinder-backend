package com.tallerwebi.item;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Implementación JPA del repositorio que gestiona el menú de cada sucursal.
 */
@Repository("repositorioMenu")
public class RepositorioMenuImpl implements RepositorioMenu {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public ItemMenuSucursal buscarPorId(UUID id) {
        return entityManager.find(ItemMenuSucursal.class, id);
    }

    @Override
    public ItemMenuSucursal buscarPorSucursalYItem(UUID sucursalId, UUID itemId) {
        try {
            return entityManager.createQuery(
                            "FROM ItemMenuSucursal WHERE sucursal.id = :sucursalId AND item.id = :itemId",
                            ItemMenuSucursal.class)
                    .setParameter("sucursalId", sucursalId)
                    .setParameter("itemId", itemId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public void guardarOActualizar(ItemMenuSucursal itemMenu) {
        if (itemMenu.getId() == null) {
            entityManager.persist(itemMenu);
        } else {
            entityManager.merge(itemMenu);
        }
    }

    @Override
    public List<ItemMenuSucursal> buscarPorSucursal(UUID sucursalId) {
        return entityManager.createQuery(
                        "FROM ItemMenuSucursal WHERE sucursal.id = :sucursalId",
                        ItemMenuSucursal.class)
                .setParameter("sucursalId", sucursalId)
                .getResultList();
    }
}
