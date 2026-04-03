package com.tallerwebi.infraestructura;

import com.tallerwebi.dominio.Local;
import com.tallerwebi.dominio.RepositorioSucursal;
import com.tallerwebi.dominio.Sucursal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository("repositorioSucursal")
public class RepositorioSucursalImpl implements RepositorioSucursal {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Sucursal sucursal) {
        entityManager.persist(sucursal);
    }
}
