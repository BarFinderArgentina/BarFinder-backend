package com.tallerwebi.local;

import com.tallerwebi.usuario.UsuarioDueno;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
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
        try {
            return entityManager.createQuery("SELECT l FROM Local l WHERE l.nombre = :nombre", Local.class)
                    .setParameter("nombre", nombre)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public Local buscarPorDuenio(UsuarioDueno duenio) {
        try {
            return entityManager.createQuery("SELECT l FROM Local l WHERE l.duenio = :duenio", Local.class)
                    .setParameter("duenio", duenio)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public Local modificar(Local local) {
        return entityManager.merge(local);
    }

    @Override
    public List<Local> obtenerTodos() {
        return entityManager.createQuery("SELECT l FROM Local l", Local.class).getResultList();
    }
}
