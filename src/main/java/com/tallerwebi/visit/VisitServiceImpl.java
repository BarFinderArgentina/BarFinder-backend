package com.tallerwebi.visit;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.reservation.Reservation;
import com.tallerwebi.reservation.ReservationRepository;
import com.tallerwebi.reservation.ReservationStatus;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.User;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.ScanQrRequestDTO;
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
    public Visit recordVisit(Visit visit, String customerEmail) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Access Denied: Only customers can record visits.");
        }
        visit.setCustomer(customer);
        visit.setStatus(VisitStatus.ACTIVE);
        return visitRepository.save(visit);
    }

    @Override
    public List<Visit> getCustomerVisits(String customerEmail) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Access Denied: Only customers can view visits.");
        }
        return visitRepository.findByCustomer(customer);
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

        Branch branch = branchRepository.findByQrToken(request.getQrData().trim());
        if (branch == null) {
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

        // Paso 9 & 10: Crear Visit
        Visit newVisit = Visit.builder()
                .customer(customer)
                .branch(branch)
                .reservation(matchedReservation)
                .origin(origin)
                .visitDate(now)
                .status(VisitStatus.ACTIVE)
                .penaltyApplied(false)
                .build();

        try {
            Visit saved = visitRepository.save(newVisit);
            return mapToQrResponseDTO(saved, false);
        } catch (DataIntegrityViolationException dive) {
            // Manejo de concurrencia ante doble escaneo simultáneo: recuperar la visita activa creada en la carrera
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

        Visit visit = visitRepository.findById(visitId);
        if (visit == null) {
            throw new ResourceNotFoundException("Visita no encontrada con ID: " + visitId);
        }

        // Validar propiedad: debe ser el cliente titular o el encargado/dueño de la sucursal
        boolean isOwnerCustomer = visit.getCustomer() != null && visit.getCustomer().getId().equals(user.getId());
        boolean isBranchManager = visit.getBranch() != null
                && visit.getBranch().getManager() != null
                && visit.getBranch().getManager().getId().equals(user.getId());

        if (!isOwnerCustomer && !isBranchManager) {
            throw new UnauthorizedVisitException("No tienes permiso para completar esta visita.");
        }

        if (visit.getStatus() == VisitStatus.COMPLETED) {
            throw new IllegalStateException("La visita ya se encuentra completada.");
        }

        visit.setStatus(VisitStatus.COMPLETED);
        Visit updated = visitRepository.update(visit);

        // Sincronizar Reservation asociada a COMPLETED mediante la máquina de estados centralizada
        if (updated.getReservation() != null && updated.getReservation().getStatus() != ReservationStatus.COMPLETED) {
            reservationService.transitionStatus(updated.getReservation(), ReservationStatus.COMPLETED);
        }

        return mapToQrResponseDTO(updated, false);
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
