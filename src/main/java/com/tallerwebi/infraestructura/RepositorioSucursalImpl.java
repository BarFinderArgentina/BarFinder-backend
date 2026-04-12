package com.tallerwebi.infraestructura;

import com.tallerwebi.dominio.ItemMenuSucursal;
import com.tallerwebi.dominio.Local;
import com.tallerwebi.dominio.RepositorioSucursal;
import com.tallerwebi.dominio.Sucursal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("repositorioSucursal")
public class RepositorioSucursalImpl implements RepositorioSucursal {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Sucursal sucursal) {
        entityManager.persist(sucursal);
    }

    @Override
    public List<ItemMenuSucursal> obtenerMenuPorSucursal(Long idSucursal) {
        return entityManager.createQuery(
                "SELECT ims FROM ItemMenuSucursal ims WHERE ims.sucursal.id = :idSucursal", ItemMenuSucursal.class)
                .setParameter("idSucursal", idSucursal)
                .getResultList();
    }

    @Override
    public Sucursal buscarPorId(Long id) {
        return entityManager.find(Sucursal.class, id);
    }

    @Override
    public Sucursal modificar(Sucursal sucursalOriginal) {
        return entityManager.merge(sucursalOriginal);
    }
}
