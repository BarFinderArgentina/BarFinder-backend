package com.tallerwebi.visit;

import com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO;
import com.tallerwebi.visit.dto.CreateReviewRequestDTO;
import com.tallerwebi.visit.dto.MenuItemRatingStatsDTO;
import com.tallerwebi.visit.dto.ReviewBatchResponseDTO;
import com.tallerwebi.visit.dto.ReviewResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ReviewService {
    ReviewResponseDTO createReview(CreateReviewRequestDTO request, String customerEmail);
    ReviewBatchResponseDTO createReviewsBatch(CreateReviewBatchRequestDTO request, String customerEmail);
    List<ReviewResponseDTO> getVisitReviews(UUID visitId, String customerEmail);
    List<ReviewResponseDTO> getVisitReviews(UUID visitId);
    MenuItemRatingStatsDTO recalculateMenuItemRating(UUID menuItemId);
    MenuItemRatingStatsDTO getMenuItemRatingStats(UUID menuItemId);
}
