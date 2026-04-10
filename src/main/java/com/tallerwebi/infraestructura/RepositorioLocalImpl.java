package com.tallerwebi.infraestructura;

import com.tallerwebi.dominio.Local;
import com.tallerwebi.dominio.RepositorioLocal;
import com.tallerwebi.dominio.UsuarioDueno;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("repositorioLocal")
public class RepositorioLocalImpl implements RepositorioLocal {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Local guardar(Local local) {
        entityManager.persist(local);
        return local;
    }

    @Override
    public Local buscarPorId(Long id) {
        return entityManager.find(Local.class, id);
    }

    @Override
    public Local buscarPorNombre(String nombre) {
        return entityManager.createQuery("SELECT l FROM Local l WHERE l.nombre = :nombre", Local.class)
                .setParameter("nombre", nombre)
                .getSingleResult();
    }

    @Override
    public Local buscarPorDuenio(UsuarioDueno duenio) {
        return entityManager.createQuery("SELECT l FROM Local l WHERE l.duenio = :duenio", Local.class)
                .setParameter("duenio", duenio)
                .getSingleResult();
    }

    @Override
    public Local modificar(Local local) {
        entityManager.merge(local);
        return local;
    }

    @Override
    public List<Local> obtenerTodos() {
        return entityManager.createQuery("SELECT l FROM Local l", Local.class).getResultList();
    }
}
