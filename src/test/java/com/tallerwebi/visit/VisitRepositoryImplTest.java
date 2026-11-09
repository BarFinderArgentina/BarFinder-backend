package com.tallerwebi.visit;

import com.tallerwebi.user.Customer;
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
public class VisitRepositoryImplTest {

    @Mock
    private EntityManager entityManagerMock;

    @Mock
    private TypedQuery<Visit> queryMock;

    @InjectMocks
    private VisitRepositoryImpl visitRepository;

    @Test
    public void testSaveAndFindByIdAndFindByCustomer() {
        Visit v = new Visit();
        v.setId(UUID.randomUUID());

        Visit saved = visitRepository.save(v);
        verify(entityManagerMock).persist(v);
        assertEquals(v, saved);

        when(entityManagerMock.find(Visit.class, v.getId())).thenReturn(v);
        assertEquals(v, visitRepository.findById(v.getId()));

        Customer c = new Customer();
        when(entityManagerMock.createQuery(anyString(), eq(Visit.class))).thenReturn(queryMock);
        when(queryMock.setParameter("customer", c)).thenReturn(queryMock);
        when(queryMock.getResultList()).thenReturn(List.of(v));

        List<Visit> list = visitRepository.findByCustomer(c);
        assertEquals(1, list.size());
    }

    @Test
    public void testUpdateAndFindActive() {
        Visit v = new Visit();
        v.setId(UUID.randomUUID());

        when(entityManagerMock.merge(v)).thenReturn(v);
        Visit updated = visitRepository.update(v);
        assertEquals(v, updated);

        Customer c = new Customer();
        com.tallerwebi.branch.Branch b = new com.tallerwebi.branch.Branch();
        UUID branchId = UUID.randomUUID();
        b.setId(branchId);

        when(entityManagerMock.createQuery(anyString(), eq(Visit.class))).thenReturn(queryMock);
        when(queryMock.setParameter(anyString(), any())).thenReturn(queryMock);
        when(queryMock.getResultList()).thenReturn(List.of(v));

        Visit active = visitRepository.findActiveByCustomerAndBranch(c, b);
        assertNotNull(active);

        Visit activeWithBranch = visitRepository.findActiveByCustomer(c, branchId);
        assertNotNull(activeWithBranch);

        Visit activeNoBranch = visitRepository.findActiveByCustomer(c, null);
        assertNotNull(activeNoBranch);
    }
}

