package com.tallerwebi.visit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<Review> createReview(@AuthenticationPrincipal Jwt jwt, @RequestBody Review review) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        Review created = reviewService.createReview(review, email);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/visit/{visitId}")
    public ResponseEntity<List<Review>> getReviewsByVisit(@PathVariable UUID visitId) {
        List<Review> list = reviewService.getVisitReviews(visitId);
        return ResponseEntity.ok(list);
    }
}
