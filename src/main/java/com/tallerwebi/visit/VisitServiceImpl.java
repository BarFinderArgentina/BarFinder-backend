package com.tallerwebi.visit;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.reservation.Reservation;
import com.tallerwebi.reservation.ReservationRepository;
import com.tallerwebi.reservation.ReservationStatus;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.User;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.ScanQrRequestDTO;
import com.tallerwebi.visit.dto.VisitRequestDTO;
import com.tallerwebi.visit.dto.VisitResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service("visitService")
@Transactional
public class VisitServiceImpl implements VisitService {

    private final VisitRepository visitRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final ReservationRepository reservationRepository;
    private final com.tallerwebi.reservation.ReservationService reservationService;

    @Autowired
    public VisitServiceImpl(
            VisitRepository visitRepository,
            UserRepository userRepository,
            BranchRepository branchRepository,
            ReservationRepository reservationRepository,
            com.tallerwebi.reservation.ReservationService reservationService) {
        this.visitRepository = visitRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.reservationRepository = reservationRepository;
        this.reservationService = reservationService;
    }

    @Override
    public VisitResponseDTO recordVisit(VisitRequestDTO request, String customerEmail) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Access Denied: Only customers can record visits.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(customer);

        Branch branch = branchRepository.findById(request.getBranchId());
        if (branch == null || Boolean.TRUE.equals(branch.getDeleted())) {
            throw new ResourceNotFoundException("Branch not found with ID: " + request.getBranchId());
        }

        Reservation reservation = null;
        if (request.getReservationId() != null) {
            reservation = reservationRepository.findById(request.getReservationId());
        }

        Visit visit = Visit.builder()
                .customer(customer)
                .branch(branch)
                .reservation(reservation)
                .origin(request.getOrigin() != null ? request.getOrigin() : VisitOrigin.WALK_IN)
                .visitDate(request.getVisitDate() != null ? request.getVisitDate() : LocalDateTime.now())
                .status(VisitStatus.ACTIVE)
                .penaltyApplied(false)
                .build();

        Visit saved = visitRepository.save(visit);
        return mapToResponseDTO(saved);
    }

    @Override
    public List<VisitResponseDTO> getCustomerVisits(String customerEmail) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Access Denied: Only customers can view visits.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(customer);

        return visitRepository.findByCustomer(customer).stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    public Visit findById(UUID id) {
        return visitRepository.findById(id);
    }

    @Override
    public QrCheckInResponseDTO checkInWithQr(ScanQrRequestDTO request, String customerEmail) {
        if (request == null || request.getQrData() == null || request.getQrData().isBlank()) {
            throw new IllegalArgumentException("El contenido del código QR es obligatorio.");
        }
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }

        User user = userRepository.findByEmail(customerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("Usuario no encontrado con email: " + customerEmail);
        }
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Acceso denegado: solo los clientes pueden realizar check-in.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(customer);

        Branch branch = branchRepository.findByQrToken(request.getQrData().trim());
        if (branch == null || Boolean.TRUE.equals(branch.getDeleted())) {
            throw new ResourceNotFoundException("No se encontró ninguna sucursal asociada al código QR: " + request.getQrData());
        }

        // Paso 5: Idempotencia y prevención de doble check-in
        Visit existingActiveVisit = visitRepository.findActiveByCustomerAndBranch(customer, branch);
        if (existingActiveVisit != null) {
            return mapToQrResponseDTO(existingActiveVisit, true);
        }

        // Paso 6: Detección de Reserva Aplicable
        int toleranceMinutes = (branch.getReservationToleranceMinutes() != null && branch.getReservationToleranceMinutes() > 0)
                ? branch.getReservationToleranceMinutes()
                : 30;

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.minusMinutes(toleranceMinutes);
        LocalDateTime windowEnd = now.plusMinutes(toleranceMinutes);

        List<Reservation> applicableReservations = reservationRepository.findApplicableReservations(
                customer, branch, windowStart, windowEnd);

        Reservation matchedReservation = null;
        VisitOrigin origin = VisitOrigin.WALK_IN;

        if (!applicableReservations.isEmpty()) {
            // Seleccionar la reserva más cercana al momento actual
            matchedReservation = applicableReservations.stream()
                    .min(Comparator.comparingLong(r -> Math.abs(Duration.between(now, r.getReservationDateTime()).toMillis())))
                    .orElse(applicableReservations.get(0));
            origin = VisitOrigin.RESERVATION;

            // Fase 2.1: Si la reserva encontrada está PENDING, confirmarla atómicamente al registrar la presencia física
            if (matchedReservation.getStatus() == ReservationStatus.PENDING) {
                matchedReservation = reservationService.transitionStatus(matchedReservation, ReservationStatus.CONFIRMED);
            }
        }

        Visit visit = Visit.builder()
                .customer(customer)
                .branch(branch)
                .reservation(matchedReservation)
                .origin(origin)
                .visitDate(now)
                .status(VisitStatus.ACTIVE)
                .penaltyApplied(false)
                .build();

        try {
            Visit saved = visitRepository.save(visit);
            return mapToQrResponseDTO(saved, false);
        } catch (DataIntegrityViolationException dive) {
            // Race condition: otro hilo o proceso creó una visita concurrente
            Visit concurrentActive = visitRepository.findActiveByCustomerAndBranch(customer, branch);
            if (concurrentActive != null) {
                return mapToQrResponseDTO(concurrentActive, true);
            }
            throw dive;
        }
    }

    @Override
    public QrCheckInResponseDTO getActiveVisit(String customerEmail, UUID branchId) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }

        User user = userRepository.findByEmail(customerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("Usuario no encontrado con email: " + customerEmail);
        }
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Acceso denegado: solo los clientes tienen visitas.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(customer);

        Visit active = visitRepository.findActiveByCustomer(customer, branchId);
        if (active == null) {
            return null;
        }
        return mapToQrResponseDTO(active, true);
    }

    @Override
    public QrCheckInResponseDTO completeVisit(UUID visitId, String customerEmail) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }

        User user = userRepository.findByEmail(customerEmail);
        if (user == null) {
            throw new ResourceNotFoundException("Usuario no encontrado con email: " + customerEmail);
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

        Visit visit = visitRepository.findById(visitId);
        if (visit == null) {
            throw new ResourceNotFoundException("Visita no encontrada con ID: " + visitId);
        }

        // Validar propiedad (Anti-IDOR): debe ser el cliente titular o el encargado/dueño de la sucursal
        String currentSub = SecurityUtils.getCurrentUserSub();
        boolean isOwnerCustomer = SecurityUtils.isSameUser(visit.getCustomer(), user, currentSub, customerEmail);
        boolean isBranchManager = visit.getBranch() != null
                && SecurityUtils.isSameUser(visit.getBranch().getManager(), user, currentSub, customerEmail);
        boolean isBranchOwner = visit.getBranch() != null && visit.getBranch().getBrand() != null
                && SecurityUtils.isSameUser(visit.getBranch().getBrand().getOwner(), user, currentSub, customerEmail);

        if (!isOwnerCustomer && !isBranchManager && !isBranchOwner) {
            throw new UnauthorizedVisitException("No tienes permiso para completar esta visita.");
        }

        if (visit.getStatus() == VisitStatus.COMPLETED) {
            throw new ConflictException("La visita ya se encuentra completada.");
        }
        if (visit.getStatus() != VisitStatus.ACTIVE) {
            throw new ConflictException("Solo se puede completar una visita activa. Estado actual: " + visit.getStatus());
        }

        visit.setStatus(VisitStatus.COMPLETED);
        Visit updated = visitRepository.update(visit);

        // Sincronizar Reservation asociada a COMPLETED mediante la máquina de estados centralizada
        if (updated.getReservation() != null && updated.getReservation().getStatus() != ReservationStatus.COMPLETED) {
            reservationService.transitionStatus(updated.getReservation(), ReservationStatus.COMPLETED);
        }

        return mapToQrResponseDTO(updated, false);
    }

    private VisitResponseDTO mapToResponseDTO(Visit v) {
        return VisitResponseDTO.builder()
                .id(v.getId())
                .branchId(v.getBranch() != null ? v.getBranch().getId() : null)
                .branchName(v.getBranch() != null ? v.getBranch().getName() : null)
                .customerId(v.getCustomer() != null ? v.getCustomer().getId() : null)
                .customerName(v.getCustomer() != null ? v.getCustomer().getFullName() : null)
                .reservationId(v.getReservation() != null ? v.getReservation().getId() : null)
                .origin(v.getOrigin())
                .status(v.getStatus())
                .visitDate(v.getVisitDate())
                .penaltyApplied(v.getPenaltyApplied())
                .build();
    }

    private QrCheckInResponseDTO mapToQrResponseDTO(Visit v, boolean alreadyCheckedIn) {
        return QrCheckInResponseDTO.builder()
                .visitId(v.getId())
                .branchId(v.getBranch() != null ? v.getBranch().getId() : null)
                .branchName(v.getBranch() != null ? v.getBranch().getName() : null)
                .origin(v.getOrigin())
                .status(v.getStatus())
                .reservationId(v.getReservation() != null ? v.getReservation().getId() : null)
                .visitDate(v.getVisitDate())
                .alreadyCheckedIn(alreadyCheckedIn)
                .build();
    }
}
