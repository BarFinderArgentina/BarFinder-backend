package com.tallerwebi.visit;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository {
    Review save(Review review);
    Review findById(UUID id);
    List<Review> findByVisit(Visit visit);
}
