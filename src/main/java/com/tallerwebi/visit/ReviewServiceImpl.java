package com.tallerwebi.visit;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service("reviewService")
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final VisitRepository visitRepository;

    @Autowired
    public ReviewServiceImpl(ReviewRepository reviewRepository, VisitRepository visitRepository) {
        this.reviewRepository = reviewRepository;
        this.visitRepository = visitRepository;
    }

    @Override
    public Review createReview(Review review, String customerEmail) {
        return reviewRepository.save(review);
    }

    @Override
    public List<Review> getVisitReviews(UUID visitId) {
        Visit visit = visitRepository.findById(visitId);
        if (visit == null) {
            return List.of();
        }
        return reviewRepository.findByVisit(visit);
    }
}
