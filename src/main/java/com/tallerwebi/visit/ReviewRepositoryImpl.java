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

    @Override
    public boolean existsByVisitIdAndMenuItemId(UUID visitId, UUID menuItemId) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(r) FROM Review r WHERE r.visit.id = :visitId AND r.menuItem.id = :menuItemId", Long.class)
                .setParameter("visitId", visitId)
                .setParameter("menuItemId", menuItemId)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Override
    public boolean existsByMenuItemId(UUID menuItemId) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(r) FROM Review r WHERE r.menuItem.id = :menuItemId", Long.class)
                .setParameter("menuItemId", menuItemId)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Override
    public com.tallerwebi.visit.dto.MenuItemRatingAggregate getRatingAggregateByMenuItem(UUID menuItemId) {
        Object[] result = (Object[]) entityManager.createQuery(
                "SELECT AVG(r.rating), COUNT(r.id) FROM Review r WHERE r.menuItem.id = :menuItemId")
                .setParameter("menuItemId", menuItemId)
                .getSingleResult();
        Double avg = result[0] != null ? ((Number) result[0]).doubleValue() : null;
        Long count = result[1] != null ? ((Number) result[1]).longValue() : 0L;
        return new com.tallerwebi.visit.dto.MenuItemRatingAggregate(avg, count);
    }

    @Override
    public Double getGlobalAverageRating() {
        Double globalAvg = entityManager.createQuery(
                "SELECT AVG(r.rating) FROM Review r WHERE r.menuItem IS NOT NULL", Double.class)
                .getSingleResult();
        return globalAvg != null ? globalAvg : null;
    }
}
