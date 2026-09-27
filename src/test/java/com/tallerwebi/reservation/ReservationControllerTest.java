package com.tallerwebi.reservation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationControllerTest {

    @Mock
    private ReservationService reservationServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private ReservationController reservationController;

    @Test
    public void testCreateReservation() {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.createReservation(any(), eq("cust@test.com"))).thenReturn(new Reservation());

        ResponseEntity<Reservation> res = reservationController.createReservation(jwtMock, new Reservation());
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void testGetReservations() {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.getCustomerReservations("cust@test.com")).thenReturn(List.of(new Reservation()));

        ResponseEntity<List<Reservation>> res = reservationController.getReservations(jwtMock);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, res.getBody().size());
    }
}
