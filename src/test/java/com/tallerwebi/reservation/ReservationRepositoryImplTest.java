package com.tallerwebi.reservation;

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
public class ReservationRepositoryImplTest {

    @Mock
    private EntityManager entityManagerMock;

    @Mock
    private TypedQuery<Reservation> queryMock;

    @InjectMocks
    private ReservationRepositoryImpl reservationRepository;

    @Test
    public void testSaveAndFindByIdAndFindByCustomer() {
        Reservation res = new Reservation();
        res.setId(UUID.randomUUID());

        Reservation saved = reservationRepository.save(res);
        verify(entityManagerMock).persist(res);
        assertEquals(res, saved);

        when(entityManagerMock.find(Reservation.class, res.getId())).thenReturn(res);
        assertEquals(res, reservationRepository.findById(res.getId()));

        Customer c = new Customer();
        when(entityManagerMock.createQuery(anyString(), eq(Reservation.class))).thenReturn(queryMock);
        when(queryMock.setParameter("customer", c)).thenReturn(queryMock);
        when(queryMock.getResultList()).thenReturn(List.of(res));

        List<Reservation> list = reservationRepository.findByCustomer(c);
        assertEquals(1, list.size());
    }
}
