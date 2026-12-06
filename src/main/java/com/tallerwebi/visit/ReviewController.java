package com.tallerwebi.visit;

import com.tallerwebi.visit.dto.CreateReviewRequestDTO;
import com.tallerwebi.visit.dto.ReviewResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<ReviewResponseDTO> createReview(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateReviewRequestDTO request) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        ReviewResponseDTO created = reviewService.createReview(request, email);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/batch")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<com.tallerwebi.visit.dto.ReviewBatchResponseDTO> createReviewsBatch(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        com.tallerwebi.visit.dto.ReviewBatchResponseDTO response = reviewService.createReviewsBatch(request, email);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/visit/{visitId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ReviewResponseDTO>> getReviewsByVisit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID visitId) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        List<ReviewResponseDTO> list = reviewService.getVisitReviews(visitId, email);
        return ResponseEntity.ok(list);
    }
}
