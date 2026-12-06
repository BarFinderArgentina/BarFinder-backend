package com.tallerwebi.user;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

/**
 * JPA implementation of UserRepository.
 */
@Repository("userRepository")
public class UserRepositoryImpl implements UserRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            entityManager.persist(user);
            return user;
        } else {
            return entityManager.merge(user);
        }
    }

    @Override
    public User findByEmail(String email) {
        try {
            return entityManager.createQuery("FROM User WHERE email = :email AND deleted = false", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public User findByUsername(String username) {
        try {
            return entityManager.createQuery("FROM User WHERE username = :username AND deleted = false", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public User findByCognitoId(String cognitoId) {
        try {
            return entityManager.createQuery("FROM User WHERE cognitoId = :cognitoId", User.class)
                    .setParameter("cognitoId", cognitoId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
