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

    @Mock
    private TypedQuery<Long> countQueryMock;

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

    @Test
    public void testExistsByVisitIdAndMenuItemId() {
        UUID visitId = UUID.randomUUID();
        UUID menuItemId = UUID.randomUUID();

        when(entityManagerMock.createQuery(anyString(), eq(Long.class))).thenReturn(countQueryMock);
        when(countQueryMock.setParameter("visitId", visitId)).thenReturn(countQueryMock);
        when(countQueryMock.setParameter("menuItemId", menuItemId)).thenReturn(countQueryMock);
        when(countQueryMock.getSingleResult()).thenReturn(1L);

        boolean exists = reviewRepository.existsByVisitIdAndMenuItemId(visitId, menuItemId);
        assertTrue(exists);

        when(countQueryMock.getSingleResult()).thenReturn(0L);
        boolean notExists = reviewRepository.existsByVisitIdAndMenuItemId(visitId, menuItemId);
        assertFalse(notExists);
    }

    @Test
    public void testExistsByMenuItemId() {
        UUID menuItemId = UUID.randomUUID();

        when(entityManagerMock.createQuery(anyString(), eq(Long.class))).thenReturn(countQueryMock);
        when(countQueryMock.setParameter("menuItemId", menuItemId)).thenReturn(countQueryMock);
        when(countQueryMock.getSingleResult()).thenReturn(2L);

        boolean exists = reviewRepository.existsByMenuItemId(menuItemId);
        assertTrue(exists);

        when(countQueryMock.getSingleResult()).thenReturn(0L);
        boolean notExists = reviewRepository.existsByMenuItemId(menuItemId);
        assertFalse(notExists);
    }
}
