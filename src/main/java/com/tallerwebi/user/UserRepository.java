package com.tallerwebi.user;

/**
 * Domain repository interface for User entity.
 */
public interface UserRepository {

    User save(User user);

    User findByEmail(String email);

    User findByUsername(String username);
    User findByCognitoId(String cognitoId);
}
