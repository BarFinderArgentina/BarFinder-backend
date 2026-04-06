package com.tallerwebi.infraestructura;

import com.tallerwebi.dominio.RepositorioUsuario;
import com.tallerwebi.dominio.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository("repositorioUsuario")
public class RepositorioUsuarioImpl implements RepositorioUsuario {

    // En Spring Boot moderno, se usa EntityManager en lugar de SessionFactory
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Usuario guardar(Usuario usuario) {
        entityManager.persist(usuario);
        return usuario;
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        try {
            // HQL moderno y limpio en lugar de la vieja API de Criteria
            return entityManager.createQuery("FROM Usuario WHERE email = :email", Usuario.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            // getSingleResult() lanza excepción si no encuentra nada.
            // La atrapamos y devolvemos null para mantener la lógica igual que antes.
            return null;
        }
    }

    @Override
    public Usuario buscarPorUsername(String username) {
        try {
            // HQL moderno y limpio en lugar de la vieja API de Criteria
            return entityManager.createQuery("FROM Usuario WHERE username = :username", Usuario.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            // getSingleResult() lanza excepción si no encuentra nada.
            // La atrapamos y devolvemos null para mantener la lógica igual que antes.
            return null;
        }
    }
}