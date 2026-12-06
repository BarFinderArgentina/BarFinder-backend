package com.tallerwebi.visit;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.reservation.Reservation;
import com.tallerwebi.reservation.ReservationRepository;
import com.tallerwebi.reservation.ReservationStatus;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.ScanQrRequestDTO;
import com.tallerwebi.visit.dto.VisitRequestDTO;
import com.tallerwebi.visit.dto.VisitResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VisitServiceImplTest {

    @Mock
    private VisitRepository visitRepositoryMock;

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private BranchRepository branchRepositoryMock;

    @Mock
    private ReservationRepository reservationRepositoryMock;

    @Mock
    private com.tallerwebi.reservation.ReservationService reservationServiceMock;

    @InjectMocks
    private VisitServiceImpl visitService;

    private Customer customer;
    private Branch branch;
    private Visit visit;
    private UUID customerId;
    private UUID branchId;
    private UUID visitId;
    private VisitRequestDTO visitRequest;

    @BeforeEach
    public void setUp() {
        customerId = UUID.randomUUID();
        customer = Customer.builder()
                .id(customerId)
                .email("cust@test.com")
                .fullName("Test Customer")
                .build();

        branchId = UUID.randomUUID();
        branch = Branch.builder()
                .id(branchId)
                .name("Bar Palermo")
                .qrToken("QR-PALERMO-123")
                .reservationToleranceMinutes(20)
                .build();

        visitId = UUID.randomUUID();
        visit = Visit.builder()
                .id(visitId)
                .customer(customer)
                .branch(branch)
                .status(VisitStatus.ACTIVE)
                .origin(VisitOrigin.WALK_IN)
                .visitDate(LocalDateTime.now())
                .build();

        visitRequest = VisitRequestDTO.builder()
                .branchId(branchId)
                .origin(VisitOrigin.WALK_IN)
                .build();
    }

    @Test
    @DisplayName("recordVisit asigna cliente, status ACTIVE y persiste exitosamente")
    public void testRecordVisitSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findById(branchId)).thenReturn(branch);
        when(visitRepositoryMock.save(any(Visit.class))).thenReturn(visit);

        VisitResponseDTO recorded = visitService.recordVisit(visitRequest, "cust@test.com");
        assertNotNull(recorded);
        assertEquals(VisitStatus.ACTIVE, recorded.getStatus());
        assertEquals("Bar Palermo", recorded.getBranchName());
    }

    @Test
    @DisplayName("recordVisit con usuario no Customer lanza UnauthorizedVisitException")
    public void testRecordVisitNotCustomerThrows() {
        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(new Owner());
        assertThrows(UnauthorizedVisitException.class, () -> visitService.recordVisit(visitRequest, "owner@test.com"));
    }

    @Test
    @DisplayName("getCustomerVisits retorna lista de visitas del cliente")
    public void testGetCustomerVisitsSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findByCustomer(customer)).thenReturn(List.of(visit));

        List<VisitResponseDTO> list = visitService.getCustomerVisits("cust@test.com");
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("getCustomerVisits con usuario no Customer lanza UnauthorizedVisitException")
    public void testGetCustomerVisitsNotCustomerThrows() {
        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(new Owner());
        assertThrows(UnauthorizedVisitException.class, () -> visitService.getCustomerVisits("owner@test.com"));
    }

    @Test
    @DisplayName("findById retorna la visita solicitada")
    public void testFindById() {
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        Visit found = visitService.findById(visitId);
        assertEquals(visit, found);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TESTS DE CHECK-IN QR (Fase 2)
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Check-in Walk-in: QR válido sin reserva aplicable crea Visit WALK_IN / ACTIVE")
    public void testCheckInWithQr_WalkIn_Success() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByQrToken("QR-PALERMO-123")).thenReturn(branch);
        when(visitRepositoryMock.findActiveByCustomerAndBranch(customer, branch)).thenReturn(null);
        when(reservationRepositoryMock.findApplicableReservations(eq(customer), eq(branch), any(), any()))
                .thenReturn(Collections.emptyList());

        when(visitRepositoryMock.save(any(Visit.class))).thenAnswer(invocation -> {
            Visit v = invocation.getArgument(0);
            v.setId(visitId);
            return v;
        });

        QrCheckInResponseDTO response = visitService.checkInWithQr(request, "cust@test.com");

        assertNotNull(response);
        assertEquals(visitId, response.getVisitId());
        assertEquals(branchId, response.getBranchId());
        assertEquals("Bar Palermo", response.getBranchName());
        assertEquals(VisitOrigin.WALK_IN, response.getOrigin());
        assertEquals(VisitStatus.ACTIVE, response.getStatus());
        assertNull(response.getReservationId());
        assertFalse(response.isAlreadyCheckedIn());

        verify(visitRepositoryMock).save(any(Visit.class));
    }

    @Test
    @DisplayName("Check-in con Reserva: QR válido y reserva dentro de tolerancia crea Visit RESERVATION / ACTIVE")
    public void testCheckInWithQr_WithReservation_Success() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");
        UUID resId = UUID.randomUUID();
        Reservation reservation = Reservation.builder()
                .id(resId)
                .customer(customer)
                .branch(branch)
                .partySize(4)
                .reservationDateTime(LocalDateTime.now().plusMinutes(5))
                .status(ReservationStatus.CONFIRMED)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByQrToken("QR-PALERMO-123")).thenReturn(branch);
        when(visitRepositoryMock.findActiveByCustomerAndBranch(customer, branch)).thenReturn(null);
        when(reservationRepositoryMock.findApplicableReservations(eq(customer), eq(branch), any(), any()))
                .thenReturn(List.of(reservation));

        when(visitRepositoryMock.save(any(Visit.class))).thenAnswer(invocation -> {
            Visit v = invocation.getArgument(0);
            v.setId(visitId);
            return v;
        });

        QrCheckInResponseDTO response = visitService.checkInWithQr(request, "cust@test.com");

        assertNotNull(response);
        assertEquals(visitId, response.getVisitId());
        assertEquals(branchId, response.getBranchId());
        assertEquals(VisitOrigin.RESERVATION, response.getOrigin());
        assertEquals(VisitStatus.ACTIVE, response.getStatus());
        assertEquals(resId, response.getReservationId());
        assertFalse(response.isAlreadyCheckedIn());
    }

    @Test
    @DisplayName("Doble escaneo: si ya existe una visita ACTIVE, devuelve la misma visita con alreadyCheckedIn = true sin duplicar")
    public void testCheckInWithQr_DuplicateActiveVisit_ReturnsExistingWithoutDuplicating() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByQrToken("QR-PALERMO-123")).thenReturn(branch);
        when(visitRepositoryMock.findActiveByCustomerAndBranch(customer, branch)).thenReturn(visit);

        QrCheckInResponseDTO response = visitService.checkInWithQr(request, "cust@test.com");

        assertNotNull(response);
        assertEquals(visitId, response.getVisitId());
        assertTrue(response.isAlreadyCheckedIn());
        verify(visitRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("QR inexistente lanza ResourceNotFoundException (404)")
    public void testCheckInWithQr_InvalidQr_ThrowsResourceNotFound() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-INVALID");

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByQrToken("QR-INVALID")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> visitService.checkInWithQr(request, "cust@test.com"));
        verify(visitRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Usuario no Customer lanza UnauthorizedVisitException (403)")
    public void testCheckInWithQr_NonCustomer_ThrowsUnauthorizedVisit() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");

        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(new Owner());

        assertThrows(UnauthorizedVisitException.class, () -> visitService.checkInWithQr(request, "owner@test.com"));
        verifyNoInteractions(branchRepositoryMock);
    }

    @Test
    @DisplayName("Sin email autenticado lanza UnauthenticatedException (401)")
    public void testCheckInWithQr_Unauthenticated_ThrowsUnauthenticatedException() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");

        assertThrows(UnauthenticatedException.class, () -> visitService.checkInWithQr(request, null));
        assertThrows(UnauthenticatedException.class, () -> visitService.checkInWithQr(request, "   "));
    }

    @Test
    @DisplayName("Request o QR vacío lanza IllegalArgumentException (400)")
    public void testCheckInWithQr_BlankQr_ThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> visitService.checkInWithQr(null, "cust@test.com"));
        assertThrows(IllegalArgumentException.class, () -> visitService.checkInWithQr(new ScanQrRequestDTO(""), "cust@test.com"));
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TESTS DE ACTIVE VISIT Y COMPLETE VISIT
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getActiveVisit retorna la visita activa del cliente")
    public void testGetActiveVisit_Found() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findActiveByCustomer(customer, branchId)).thenReturn(visit);

        QrCheckInResponseDTO response = visitService.getActiveVisit("cust@test.com", branchId);
        assertNotNull(response);
        assertEquals(visitId, response.getVisitId());
    }

    @Test
    @DisplayName("getActiveVisit retorna null si no hay visita activa")
    public void testGetActiveVisit_NotFound_ReturnsNull() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findActiveByCustomer(customer, null)).thenReturn(null);

        QrCheckInResponseDTO response = visitService.getActiveVisit("cust@test.com", null);
        assertNull(response);
    }

    @Test
    @DisplayName("completeVisit pasa Visit a COMPLETED y sincroniza Reservation asociada a COMPLETED mediante centralización")
    public void testCompleteVisit_Success() {
        UUID resId = UUID.randomUUID();
        Reservation reservation = Reservation.builder()
                .id(resId)
                .status(ReservationStatus.CONFIRMED)
                .build();
        visit.setReservation(reservation);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(visitRepositoryMock.update(any(Visit.class))).thenReturn(visit);
        when(reservationServiceMock.transitionStatus(reservation, ReservationStatus.COMPLETED)).thenAnswer(inv -> {
            reservation.setStatus(ReservationStatus.COMPLETED);
            return reservation;
        });

        QrCheckInResponseDTO response = visitService.completeVisit(visitId, "cust@test.com");

        assertNotNull(response);
        assertEquals(VisitStatus.COMPLETED, visit.getStatus());
        assertEquals(ReservationStatus.COMPLETED, reservation.getStatus());
        verify(visitRepositoryMock).update(visit);
        verify(reservationServiceMock).transitionStatus(reservation, ReservationStatus.COMPLETED);
    }

    @Test
    @DisplayName("Check-in con Reserva PENDING transiciona atómicamente a CONFIRMED y luego completeVisit a COMPLETED")
    public void testCheckInWithQr_PendingReservation_TransitionsToConfirmed_ThenCompleteVisit_TransitionsToCompleted() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");
        UUID resId = UUID.randomUUID();
        Reservation reservation = Reservation.builder()
                .id(resId)
                .customer(customer)
                .branch(branch)
                .partySize(2)
                .reservationDateTime(LocalDateTime.now().plusMinutes(10))
                .status(ReservationStatus.PENDING)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByQrToken("QR-PALERMO-123")).thenReturn(branch);
        when(visitRepositoryMock.findActiveByCustomerAndBranch(customer, branch)).thenReturn(null);
        when(reservationRepositoryMock.findApplicableReservations(eq(customer), eq(branch), any(), any()))
                .thenReturn(List.of(reservation));
        when(reservationServiceMock.transitionStatus(reservation, ReservationStatus.CONFIRMED)).thenAnswer(inv -> {
            reservation.setStatus(ReservationStatus.CONFIRMED);
            return reservation;
        });

        when(visitRepositoryMock.save(any(Visit.class))).thenAnswer(invocation -> {
            Visit v = invocation.getArgument(0);
            v.setId(visitId);
            return v;
        });

        // 1. Escaneo QR -> Check-in
        QrCheckInResponseDTO checkInResponse = visitService.checkInWithQr(request, "cust@test.com");

        assertNotNull(checkInResponse);
        assertEquals(VisitOrigin.RESERVATION, checkInResponse.getOrigin());
        assertEquals(VisitStatus.ACTIVE, checkInResponse.getStatus());
        assertEquals(resId, checkInResponse.getReservationId());
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
        verify(reservationServiceMock).transitionStatus(reservation, ReservationStatus.CONFIRMED);
        verify(visitRepositoryMock).save(any(Visit.class));

        // 2. completeVisit posterior
        visit.setReservation(reservation);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(visitRepositoryMock.update(any(Visit.class))).thenReturn(visit);
        when(reservationServiceMock.transitionStatus(reservation, ReservationStatus.COMPLETED)).thenAnswer(inv -> {
            reservation.setStatus(ReservationStatus.COMPLETED);
            return reservation;
        });

        QrCheckInResponseDTO completeResponse = visitService.completeVisit(visitId, "cust@test.com");

        assertNotNull(completeResponse);
        assertEquals(VisitStatus.COMPLETED, visit.getStatus());
        assertEquals(ReservationStatus.COMPLETED, reservation.getStatus());
        verify(reservationServiceMock).transitionStatus(reservation, ReservationStatus.COMPLETED);
    }

    @Test
    @DisplayName("Check-in con Reserva ya CONFIRMED mantiene su estado sin alterarlo prematuramente")
    public void testCheckInWithQr_ConfirmedReservation_MaintainsConfirmed() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");
        UUID resId = UUID.randomUUID();
        Reservation reservation = Reservation.builder()
                .id(resId)
                .customer(customer)
                .branch(branch)
                .partySize(2)
                .reservationDateTime(LocalDateTime.now().plusMinutes(10))
                .status(ReservationStatus.CONFIRMED)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByQrToken("QR-PALERMO-123")).thenReturn(branch);
        when(visitRepositoryMock.findActiveByCustomerAndBranch(customer, branch)).thenReturn(null);
        when(reservationRepositoryMock.findApplicableReservations(eq(customer), eq(branch), any(), any()))
                .thenReturn(List.of(reservation));

        when(visitRepositoryMock.save(any(Visit.class))).thenAnswer(invocation -> {
            Visit v = invocation.getArgument(0);
            v.setId(visitId);
            return v;
        });

        QrCheckInResponseDTO checkInResponse = visitService.checkInWithQr(request, "cust@test.com");

        assertNotNull(checkInResponse);
        assertEquals(VisitOrigin.RESERVATION, checkInResponse.getOrigin());
        assertEquals(VisitStatus.ACTIVE, checkInResponse.getStatus());
        assertEquals(resId, checkInResponse.getReservationId());
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
        // No se debe invocar transitionStatus sobre una reserva ya confirmada
        verify(reservationServiceMock, never()).transitionStatus(eq(reservation), any());
    }

    @Test
    @DisplayName("Doble escaneo con visita ACTIVE no modifica la Reservation ni produce efectos secundarios")
    public void testCheckInWithQr_DuplicateActiveVisit_DoesNotTouchReservation() {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByQrToken("QR-PALERMO-123")).thenReturn(branch);
        when(visitRepositoryMock.findActiveByCustomerAndBranch(customer, branch)).thenReturn(visit);

        QrCheckInResponseDTO response = visitService.checkInWithQr(request, "cust@test.com");

        assertNotNull(response);
        assertTrue(response.isAlreadyCheckedIn());
        verify(reservationRepositoryMock, never()).findApplicableReservations(any(), any(), any(), any());
        verify(reservationServiceMock, never()).transitionStatus(any(), any());
        verify(visitRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("completeVisit sobre visita ya COMPLETED lanza ConflictException (409)")
    public void testCompleteVisit_AlreadyCompleted_ThrowsConflictException() {
        visit.setStatus(VisitStatus.COMPLETED);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        assertThrows(ConflictException.class, () -> visitService.completeVisit(visitId, "cust@test.com"));
        verify(visitRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("completeVisit sobre visita CANCELLED o PENDING lanza ConflictException (409)")
    public void testCompleteVisit_CancelledOrPending_ThrowsConflictException() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        visit.setStatus(VisitStatus.CANCELLED);
        assertThrows(ConflictException.class, () -> visitService.completeVisit(visitId, "cust@test.com"));

        visit.setStatus(VisitStatus.PENDING);
        assertThrows(ConflictException.class, () -> visitService.completeVisit(visitId, "cust@test.com"));

        verify(visitRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("completeVisit por usuario que no es dueño ni encargado lanza UnauthorizedVisitException (403)")
    public void testCompleteVisit_ForeignUser_ThrowsUnauthorizedVisit() {
        Customer otherCustomer = Customer.builder()
                .id(UUID.randomUUID())
                .email("other@test.com")
                .build();

        when(userRepositoryMock.findByEmail("other@test.com")).thenReturn(otherCustomer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        assertThrows(UnauthorizedVisitException.class, () -> visitService.completeVisit(visitId, "other@test.com"));
        verify(visitRepositoryMock, never()).update(any());
    }
}
