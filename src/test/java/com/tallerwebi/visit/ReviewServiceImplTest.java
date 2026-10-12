package com.tallerwebi.visit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepositoryMock;

    @Mock
    private VisitRepository visitRepositoryMock;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Test
    public void testCreateReview() {
        Review review = new Review();
        when(reviewRepositoryMock.save(any(Review.class))).thenReturn(review);

        Review created = reviewService.createReview(review, "cust@test.com");
        assertEquals(review, created);
    }

    @Test
    public void testGetVisitReviewsSuccess() {
        UUID visitId = UUID.randomUUID();
        Visit visit = new Visit();
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(reviewRepositoryMock.findByVisit(visit)).thenReturn(List.of(new Review()));

        List<Review> list = reviewService.getVisitReviews(visitId);
        assertEquals(1, list.size());
    }

    @Test
    public void testGetVisitReviewsVisitNotFoundReturnsEmpty() {
        UUID visitId = UUID.randomUUID();
        when(visitRepositoryMock.findById(visitId)).thenReturn(null);

        List<Review> list = reviewService.getVisitReviews(visitId);
        assertTrue(list.isEmpty());
    }
}
