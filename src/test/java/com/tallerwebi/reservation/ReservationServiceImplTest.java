package com.tallerwebi.reservation;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.reservation.dto.ReservationRequestDTO;
import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Manager;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepositoryMock;

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private BranchRepository branchRepositoryMock;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Customer customer;
    private Reservation reservation;
    private UUID reservationId;
    private UUID branchId;
    private Branch branch;
    private ReservationRequestDTO requestDTO;

    @BeforeEach
    public void setUp() {
        customer = new Customer();
        customer.setEmail("cust@test.com");

        Owner owner = new Owner();
        owner.setEmail("owner@test.com");
        Brand brand = Brand.builder().id(UUID.randomUUID()).name("Test Brand").owner(owner).build();

        branchId = UUID.randomUUID();
        branch = Branch.builder()
                .id(branchId)
                .name("Test Bar")
                .brand(brand)
                .capacity(50L)
                .acceptsReservations(true)
                .deleted(false)
                .build();

        reservationId = UUID.randomUUID();
        reservation = new Reservation();
        reservation.setId(reservationId);
        reservation.setPartySize(4);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(customer);
        reservation.setBranch(branch);
        reservation.setReservationDateTime(LocalDateTime.now().plusDays(1));

        requestDTO = ReservationRequestDTO.builder()
                .branchId(branchId)
                .partySize(4)
                .reservationDateTime(LocalDateTime.now().plusDays(1))
                .build();
    }

    @Test
    public void testCreateReservationSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByIdForUpdate(branchId)).thenReturn(branch);
        when(reservationRepositoryMock.sumActivePartySizeInWindow(eq(branch), any(), any())).thenReturn(0L);
        when(reservationRepositoryMock.save(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO created = reservationService.createReservation(requestDTO, "cust@test.com");

        assertNotNull(created);
        assertEquals(ReservationStatus.PENDING, created.getStatus());
    }

    @Test
    public void testCreateReservationBranchNotAcceptingReservationsThrowsConflict() {
        branch.setAcceptsReservations(false);
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByIdForUpdate(branchId)).thenReturn(branch);

        assertThrows(ConflictException.class, () -> reservationService.createReservation(requestDTO, "cust@test.com"));
    }

    @Test
    public void testCreateReservationOverbookingThrowsConflict() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByIdForUpdate(branchId)).thenReturn(branch);
        when(reservationRepositoryMock.sumActivePartySizeInWindow(eq(branch), any(), any())).thenReturn(48L);

        assertThrows(ConflictException.class, () -> reservationService.createReservation(requestDTO, "cust@test.com"));
    }

    @Test
    public void testCreateReservationDeletedBranchThrowsNotFound() {
        branch.setDeleted(true);
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(branchRepositoryMock.findByIdForUpdate(branchId)).thenReturn(branch);

        assertThrows(ResourceNotFoundException.class, () -> reservationService.createReservation(requestDTO, "cust@test.com"));
    }

    @Test
    public void testGetBranchReservationsSuccess() {
        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(branch.getBrand().getOwner());
        when(branchRepositoryMock.findById(branchId)).thenReturn(branch);
        when(reservationRepositoryMock.findByBranch(eq(branch), any(), any(), any())).thenReturn(List.of(reservation));

        List<ReservationResponseDTO> list = reservationService.getBranchReservations(branchId, LocalDate.now(), ReservationStatus.PENDING, "owner@test.com");
        assertEquals(1, list.size());
    }

    @Test
    public void testGetBranchReservationsAntiIdorThrowsAccessDenied() {
        when(userRepositoryMock.findByEmail("attacker@test.com")).thenReturn(new Customer());
        when(branchRepositoryMock.findById(branchId)).thenReturn(branch);

        assertThrows(AccessDeniedException.class, () ->
                reservationService.getBranchReservations(branchId, null, null, "attacker@test.com"));
    }

    @Test
    public void testGetReservationByIdTitularCustomerSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        ReservationResponseDTO found = reservationService.getReservationById(reservationId, "cust@test.com");
        assertNotNull(found);
        assertEquals(reservationId, found.getId());
    }

    @Test
    public void testGetReservationByIdAntiIdorThrowsAccessDenied() {
        when(userRepositoryMock.findByEmail("attacker@test.com")).thenReturn(new Customer());
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(AccessDeniedException.class, () ->
                reservationService.getReservationById(reservationId, "attacker@test.com"));
    }

    @Test
    public void testUpdateReservationStatusAntiIdorThrowsAccessDenied() {
        when(userRepositoryMock.findByEmail("attacker@test.com")).thenReturn(new Customer());
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(AccessDeniedException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.CONFIRMED, "attacker@test.com"));
    }

    @Test
    public void testCreateReservationNotCustomerThrows() {
        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(new Owner());

        assertThrows(RuntimeException.class, () -> reservationService.createReservation(requestDTO, "owner@test.com"));
    }

    @Test
    public void testGetCustomerReservationsSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findByCustomer(customer)).thenReturn(List.of(reservation));

        List<ReservationResponseDTO> list = reservationService.getCustomerReservations("cust@test.com");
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

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    // TESTS DE CICLO DE VIDA DE RESERVATION (Fase 2 - Paso 22)
    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    @Test
    @DisplayName("Transición PENDING -> CONFIRMED es válida para Owner")
    public void testUpdateStatus_PendingToConfirmed_Success() {
        reservation.setStatus(ReservationStatus.PENDING);

        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(branch.getBrand().getOwner());
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);
        when(reservationRepositoryMock.update(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO updated = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.CONFIRMED, "owner@test.com");

        assertNotNull(updated);
        assertEquals(ReservationStatus.CONFIRMED, updated.getStatus());
        verify(reservationRepositoryMock).update(reservation);
    }

    @Test
    @DisplayName("Transición PENDING -> CONFIRMED por Customer lanza AccessDeniedException (403)")
    public void testUpdateStatus_CustomerConfirmThrowsAccessDenied() {
        reservation.setStatus(ReservationStatus.PENDING);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(AccessDeniedException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.CONFIRMED, "cust@test.com"));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("Transición CONFIRMED -> COMPLETED por Customer lanza AccessDeniedException (403)")
    public void testUpdateStatus_CustomerCompleteThrowsAccessDenied() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(AccessDeniedException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.COMPLETED, "cust@test.com"));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("Manager asignado puede transicionar PENDING -> CONFIRMED -> COMPLETED y CANCELLED")
    public void testUpdateStatus_ManagerCanConfirmCompleteAndCancel() {
        Manager manager = new Manager();
        manager.setEmail("manager@test.com");
        branch.setManager(manager);

        when(userRepositoryMock.findByEmail("manager@test.com")).thenReturn(manager);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);
        when(reservationRepositoryMock.update(any(Reservation.class))).thenReturn(reservation);

        reservation.setStatus(ReservationStatus.PENDING);
        ReservationResponseDTO confirmed = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.CONFIRMED, "manager@test.com");
        assertEquals(ReservationStatus.CONFIRMED, confirmed.getStatus());

        ReservationResponseDTO completed = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.COMPLETED, "manager@test.com");
        assertEquals(ReservationStatus.COMPLETED, completed.getStatus());

        reservation.setStatus(ReservationStatus.PENDING);
        ReservationResponseDTO cancelled = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.CANCELLED, "manager@test.com");
        assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());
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
    @DisplayName("Transición CONFIRMED -> COMPLETED es válida para Owner")
    public void testUpdateStatus_ConfirmedToCompleted_Success() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(branch.getBrand().getOwner());
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);
        when(reservationRepositoryMock.update(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO updated = reservationService.updateReservationStatus(
                reservationId, ReservationStatus.COMPLETED, "owner@test.com");

        assertNotNull(updated);
        assertEquals(ReservationStatus.COMPLETED, updated.getStatus());
    }

    @Test
    @DisplayName("Transición desde CANCELLED (terminal) debe ser rechazada")
    public void testUpdateStatus_FromCancelled_ThrowsException() {
        reservation.setStatus(ReservationStatus.CANCELLED);

        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(branch.getBrand().getOwner());
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(IllegalArgumentException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.CONFIRMED, "owner@test.com"));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("TransiciÃ³n desde COMPLETED (terminal) debe ser rechazada")
    public void testUpdateStatus_FromCompleted_ThrowsException() {
        reservation.setStatus(ReservationStatus.COMPLETED);

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findById(reservationId)).thenReturn(reservation);

        assertThrows(IllegalArgumentException.class, () ->
                reservationService.updateReservationStatus(reservationId, ReservationStatus.CANCELLED, "cust@test.com"));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("TransiciÃ³n invÃ¡lida CONFIRMED -> PENDING debe ser rechazada")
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

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    // TESTS ESPECÃFICOS DE transitionStatus (CentralizaciÃ³n de MÃ¡quina de Estados)
    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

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
    @DisplayName("transitionStatus: PENDING -> COMPLETED es invÃ¡lida y debe ser rechazada")
    public void testTransitionStatus_PendingToCompleted_ThrowsIllegalArgumentException() {
        reservation.setStatus(ReservationStatus.PENDING);
        assertThrows(IllegalArgumentException.class, () ->
                reservationService.transitionStatus(reservation, ReservationStatus.COMPLETED));
        verify(reservationRepositoryMock, never()).update(any());
    }

    @Test
    @DisplayName("transitionStatus: PENDING -> CONFIRMED es vÃ¡lida")
    public void testTransitionStatus_PendingToConfirmed_Success() {
        reservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepositoryMock.update(reservation)).thenReturn(reservation);

        Reservation updated = reservationService.transitionStatus(reservation, ReservationStatus.CONFIRMED);

        assertEquals(ReservationStatus.CONFIRMED, updated.getStatus());
        verify(reservationRepositoryMock).update(reservation);
    }

    @Test
    @DisplayName("transitionStatus: CONFIRMED -> COMPLETED es vÃ¡lida")
    public void testTransitionStatus_ConfirmedToCompleted_Success() {
        reservation.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepositoryMock.update(reservation)).thenReturn(reservation);

        Reservation updated = reservationService.transitionStatus(reservation, ReservationStatus.COMPLETED);

        assertEquals(ReservationStatus.COMPLETED, updated.getStatus());
        verify(reservationRepositoryMock).update(reservation);
    }
}
