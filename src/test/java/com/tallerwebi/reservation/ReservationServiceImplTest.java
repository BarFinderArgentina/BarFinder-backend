package com.tallerwebi.reservation;

import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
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
public class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepositoryMock;

    @Mock
    private UserRepository userRepositoryMock;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Customer customer;
    private Reservation reservation;

    @BeforeEach
    public void setUp() {
        customer = new Customer();
        customer.setEmail("cust@test.com");

        reservation = new Reservation();
        reservation.setId(UUID.randomUUID());
        reservation.setPartySize(4);
    }

    @Test
    public void testCreateReservationSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.save(any(Reservation.class))).thenReturn(reservation);

        Reservation created = reservationService.createReservation(reservation, "cust@test.com");

        assertNotNull(created);
        assertEquals(ReservationStatus.PENDING, reservation.getStatus());
        assertEquals(customer, reservation.getCustomer());
    }

    @Test
    public void testCreateReservationNotCustomerThrows() {
        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(new Owner());

        assertThrows(RuntimeException.class, () -> reservationService.createReservation(reservation, "owner@test.com"));
    }

    @Test
    public void testGetCustomerReservationsSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findByCustomer(customer)).thenReturn(List.of(reservation));

        List<Reservation> list = reservationService.getCustomerReservations("cust@test.com");
        assertEquals(1, list.size());
    }

    @Test
    public void testGetCustomerReservationsNotCustomerThrows() {
        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(new Owner());

        assertThrows(RuntimeException.class, () -> reservationService.getCustomerReservations("owner@test.com"));
    }

    @Test
    public void testFindById() {
        UUID id = UUID.randomUUID();
        when(reservationRepositoryMock.findById(id)).thenReturn(reservation);

        Reservation found = reservationService.findById(id);
        assertEquals(reservation, found);
    }
}
