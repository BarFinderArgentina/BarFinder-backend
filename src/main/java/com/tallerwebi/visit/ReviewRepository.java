package com.tallerwebi.visit;

import com.tallerwebi.visit.dto.MenuItemRatingAggregate;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository {
    Review save(Review review);
    Review findById(UUID id);
    List<Review> findByVisit(Visit visit);
    boolean existsByVisitIdAndMenuItemId(UUID visitId, UUID menuItemId);
    boolean existsByMenuItemId(UUID menuItemId);
    MenuItemRatingAggregate getRatingAggregateByMenuItem(UUID menuItemId);
    Double getGlobalAverageRating();
}
