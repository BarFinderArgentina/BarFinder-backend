package com.tallerwebi.brand;

import com.tallerwebi.user.Owner;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository("brandRepository")
public class BrandRepositoryImpl implements BrandRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Brand save(Brand brand) {
        entityManager.persist(brand);
        return brand;
    }

    @Override
    public Brand findById(UUID id) {
        return entityManager.find(Brand.class, id);
    }

    @Override
    public Brand findByName(String name) {
        try {
            return entityManager.createQuery("SELECT b FROM Brand b WHERE b.name = :name", Brand.class)
                    .setParameter("name", name)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public Brand findByOwner(Owner owner) {
        try {
            return entityManager.createQuery("SELECT b FROM Brand b WHERE b.owner = :owner", Brand.class)
                    .setParameter("owner", owner)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public Brand update(Brand brand) {
        return entityManager.merge(brand);
    }

    @Override
    public List<Brand> findAll() {
        return entityManager.createQuery("SELECT b FROM Brand b", Brand.class).getResultList();
    }
}
