package com.tallerwebi.visit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewControllerTest {

    @Mock
    private ReviewService reviewServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private ReviewController reviewController;

    @Test
    public void testCreateReview() {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reviewServiceMock.createReview(any(), eq("cust@test.com"))).thenReturn(new Review());

        ResponseEntity<Review> res = reviewController.createReview(jwtMock, new Review());
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void testGetReviewsByVisit() {
        UUID visitId = UUID.randomUUID();
        when(reviewServiceMock.getVisitReviews(visitId)).thenReturn(List.of(new Review()));

        ResponseEntity<List<Review>> res = reviewController.getReviewsByVisit(visitId);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, res.getBody().size());
    }
}
