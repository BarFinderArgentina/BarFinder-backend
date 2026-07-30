package com.tallerwebi.sucursal;

import com.tallerwebi.item.ItemMenuSucursal;
import com.tallerwebi.local.Local;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Implementación JPA del repositorio de Sucursal.
 * Movida de {@code infraestructura/} a su feature package.
 */
@Repository("repositorioSucursal")
public class RepositorioSucursalImpl implements RepositorioSucursal {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Sucursal guardar(Sucursal sucursal) {
        entityManager.persist(sucursal);
        return sucursal;
    }

    @Override
    public Sucursal modificar(Sucursal sucursalAlmacenada) {
        return entityManager.merge(sucursalAlmacenada);
    }

    @Override
    public Sucursal buscarPorId(UUID id) {
        return entityManager.find(Sucursal.class, id);
    }

    @Override
    public List<Sucursal> obtenerTodasLasSucursales() {
        return entityManager.createQuery("SELECT s FROM Sucursal s", Sucursal.class)
                .getResultList();
    }

    @Override
    public List<Sucursal> obtenerPorLocal(Local local) {
        return entityManager.createQuery(
                        "SELECT s FROM Sucursal s WHERE s.local = :local", Sucursal.class)
                .setParameter("local", local)
                .getResultList();
    }

    @Override
    public List<ItemMenuSucursal> obtenerMenuPorSucursal(UUID idSucursal) {
        return entityManager.createQuery(
                        "SELECT ims FROM ItemMenuSucursal ims WHERE ims.sucursal.id = :idSucursal",
                        ItemMenuSucursal.class)
                .setParameter("idSucursal", idSucursal)
                .getResultList();
    }

    @Override
    public List<ItemMenuSucursal> buscarPorItemOrdenadoPorCalificacion(String query) {
        String patron = "%" + query.toLowerCase() + "%";
        return entityManager.createQuery(
                "SELECT ims FROM ItemMenuSucursal ims " +
                "JOIN FETCH ims.item i " +
                "JOIN FETCH ims.sucursal s " +
                "WHERE (LOWER(i.nombre) LIKE :patron OR LOWER(i.descripcion) LIKE :patron) " +
                "AND ims.activo = true AND ims.disponibilidad = true " +
                "ORDER BY COALESCE(ims.promedio, 0.0) DESC, s.nombre ASC",
                ItemMenuSucursal.class)
                .setParameter("patron", patron)
                .getResultList();
    }
}
