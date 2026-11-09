package com.tallerwebi.reservation;

import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
    private UUID reservationId;

    @BeforeEach
    public void setUp() {
        customer = new Customer();
        customer.setEmail("cust@test.com");

        reservationId = UUID.randomUUID();
        reservation = new Reservation();
        reservation.setId(reservationId);
        reservation.setPartySize(4);
        reservation.setStatus(ReservationStatus.PENDING);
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
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        Reservation found = reservationService.findById(reservationId);
        assertEquals(reservation, found);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TESTS DE CICLO DE VIDA DE RESERVATION (Fase 2 - Paso 22)
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Transición PENDING -> CONFIRMED es válida")
    public void testUpdateStatus_PendingToConfirmed_Success() {
        reservation.setStatus(ReservationStatus.PENDING);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);
        when(reservationRepositoryMock.update(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO updated = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.CONFIRMED, "cust@test.com");

        assertNotNull(updated);
        assertEquals(ReservationStatus.CONFIRMED, updated.getStatus());
        verify(reservationRepositoryMock).update(reservation);
    }

    @Test
    @DisplayName("Transición PENDING -> CANCELLED es válida")
    public void testUpdateStatus_PendingToCancelled_Success() {
        reservation.setStatus(ReservationStatus.PENDING);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);
        when(reservationRepositoryMock.update(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO updated = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.CANCELLED, "cust@test.com");

        assertNotNull(updated);
        assertEquals(ReservationStatus.CANCELLED, updated.getStatus());
    }

    @Test
    @DisplayName("Transición CONFIRMED -> CANCELLED es válida")
    public void testUpdateStatus_ConfirmedToCancelled_Success() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);
        when(reservationRepositoryMock.update(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO updated = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.CANCELLED, "cust@test.com");

        assertNotNull(updated);
        assertEquals(ReservationStatus.CANCELLED, updated.getStatus());
    }

    @Test
    @DisplayName("Transición CONFIRMED -> COMPLETED es válida")
    public void testUpdateStatus_ConfirmedToCompleted_Success() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);
        when(reservationRepositoryMock.update(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO updated = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.COMPLETED, "cust@test.com");

        assertNotNull(updated);
        assertEquals(ReservationStatus.COMPLETED, updated.getStatus());
    }

    @Test
    @DisplayName("Transición desde CANCELLED (terminal) debe ser rechazada")
    public void testUpdateStatus_FromCancelled_ThrowsException() {
        reservation.setStatus(ReservationStatus.CANCELLED);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(IllegalArgumentException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.CONFIRMED, "cust@test.com"));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("Transición desde COMPLETED (terminal) debe ser rechazada")
    public void testUpdateStatus_FromCompleted_ThrowsException() {
        reservation.setStatus(ReservationStatus.COMPLETED);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(IllegalArgumentException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.CANCELLED, "cust@test.com"));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("Transición inválida CONFIRMED -> PENDING debe ser rechazada")
    public void testUpdateStatus_ConfirmedToPending_ThrowsException() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(IllegalArgumentException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.PENDING, "cust@test.com"));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("updateReservationStatus con reserva inexistente lanza ResourceNotFoundException (404)")
    public void testUpdateStatus_NotFound_ThrowsException() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.CONFIRMED, "cust@test.com"));
    }

    @Test
    @DisplayName("updateReservationStatus sin email lanza UnauthenticatedException (401)")
    public void testUpdateStatus_Unauthenticated_ThrowsException() {
        assertThrows(UnauthenticatedException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.CONFIRMED, null));
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TESTS ESPECÍFICOS DE transitionStatus (Centralización de Máquina de Estados)
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("transitionStatus: null reservation lanza ResourceNotFoundException")
    public void testTransitionStatus_NullReservation_ThrowsException() {
        assertThrows(ResourceNotFoundException.class, () ->
                reservationService.transitionStatus(null, ReservationStatus.CONFIRMED));
    }

    @Test
    @DisplayName("transitionStatus: mismo estado no realiza update y devuelve la reserva sin cambios")
    public void testTransitionStatus_SameStatus_NoUpdate() {
        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation result = reservationService.transitionStatus(reservation, ReservationStatus.CONFIRMED);
        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("transitionStatus: PENDING -> COMPLETED es inválida y debe ser rechazada")
    public void testTransitionStatus_PendingToCompleted_ThrowsIllegalArgumentException() {
        reservation.setStatus(ReservationStatus.PENDING);
        assertThrows(IllegalArgumentException.class, () ->
                reservationService.transitionStatus(reservation, ReservationStatus.COMPLETED));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("transitionStatus: PENDING -> CONFIRMED es válida")
    public void testTransitionStatus_PendingToConfirmed_Success() {
        reservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepositoryMock.update(reservation)).thenReturn(reservation);

        Reservation updated = reservationService.transitionStatus(reservation, ReservationStatus.CONFIRMED);

        assertEquals(ReservationStatus.CONFIRMED, updated.getStatus());
        verify(reservationRepositoryMock).update(reservation);
    }

    @Test
    @DisplayName("transitionStatus: CONFIRMED -> COMPLETED es válida")
    public void testTransitionStatus_ConfirmedToCompleted_Success() {
        reservation.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepositoryMock.update(reservation)).thenReturn(reservation);

        Reservation updated = reservationService.transitionStatus(reservation, ReservationStatus.COMPLETED);

        assertEquals(ReservationStatus.COMPLETED, updated.getStatus());
        verify(reservationRepositoryMock).update(reservation);
    }
}
