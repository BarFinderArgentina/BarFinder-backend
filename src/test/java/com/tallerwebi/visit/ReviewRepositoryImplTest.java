package com.tallerwebi.visit;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewRepositoryImplTest {

    @Mock
    private EntityManager entityManagerMock;

    @Mock
    private TypedQuery<Review> queryMock;

    @InjectMocks
    private ReviewRepositoryImpl reviewRepository;

    @Test
    public void testSaveAndFindByIdAndFindByVisit() {
        Review r = new Review();
        r.setId(UUID.randomUUID());

        Review saved = reviewRepository.save(r);
        verify(entityManagerMock).persist(r);
        assertEquals(r, saved);

        when(entityManagerMock.find(Review.class, r.getId())).thenReturn(r);
        assertEquals(r, reviewRepository.findById(r.getId()));

        Visit v = new Visit();
        when(entityManagerMock.createQuery(anyString(), eq(Review.class))).thenReturn(queryMock);
        when(queryMock.setParameter("visit", v)).thenReturn(queryMock);
        when(queryMock.getResultList()).thenReturn(List.of(r));

        List<Review> list = reviewRepository.findByVisit(v);
        assertEquals(1, list.size());
    }
}
