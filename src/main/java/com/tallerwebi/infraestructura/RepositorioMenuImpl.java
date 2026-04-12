package com.tallerwebi.infraestructura;

import com.tallerwebi.dominio.ItemMenuSucursal;
import com.tallerwebi.dominio.RepositorioMenu;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("repositorioMenu")
public class RepositorioMenuImpl implements RepositorioMenu {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public ItemMenuSucursal buscarPorSucursalYItem(Long sucursalId, Long itemId) {
        try {
            return entityManager.createQuery("FROM ItemMenuSucursal WHERE sucursal.id = :sucursalId AND item.id = :itemId", ItemMenuSucursal.class)
                    .setParameter("sucursalId", sucursalId)
                    .setParameter("itemId", itemId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null; // Si no existe, devolvemos null para que el servicio lo cree
        }
    }

    @Override
    public void guardarOActualizar(ItemMenuSucursal itemMenu) {
        if (itemMenu.getId() == null) {
            entityManager.persist(itemMenu);
        } else {
            entityManager.merge(itemMenu); // Actualiza si ya existía
        }
    }

    @Override
    public List<ItemMenuSucursal> buscarPorSucursal(Long sucursalId) {
        try {
            return entityManager.createQuery("FROM ItemMenuSucursal WHERE sucursal.id = :sucursalId", ItemMenuSucursal.class)
                    .setParameter("sucursalId", sucursalId)
                    .getResultList();
        } catch (Exception e) {
            return null;
        }
    }
}
