package com.tallerwebi.infraestructura;

import com.tallerwebi.dominio.Local;
import com.tallerwebi.dominio.RepositorioLocal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository("repositorioLocal")
public class RepositorioLocalImpl implements RepositorioLocal {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Local local) {
        entityManager.persist(local);
    }
}
