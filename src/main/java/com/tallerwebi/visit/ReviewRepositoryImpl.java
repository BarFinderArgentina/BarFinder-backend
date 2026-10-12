package com.tallerwebi.visit;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository("reviewRepository")
public class ReviewRepositoryImpl implements ReviewRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Review save(Review review) {
        entityManager.persist(review);
        return review;
    }

    @Override
    public Review findById(UUID id) {
        return entityManager.find(Review.class, id);
    }

    @Override
    public List<Review> findByVisit(Visit visit) {
        return entityManager.createQuery("SELECT r FROM Review r WHERE r.visit = :visit", Review.class)
                .setParameter("visit", visit)
                .getResultList();
    }
}
