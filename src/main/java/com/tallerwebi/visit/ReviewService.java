package com.tallerwebi.visit;

import java.util.List;
import java.util.UUID;

public interface ReviewService {
    Review createReview(Review review, String customerEmail);
    List<Review> getVisitReviews(UUID visitId);
}
