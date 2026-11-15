package com.tallerwebi.reservation;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.reservation.dto.ReservationRequestDTO;
import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.User;
import com.tallerwebi.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("reservationService")
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;

    @Autowired
    public ReservationServiceImpl(
            ReservationRepository reservationRepository,
            UserRepository userRepository,
            BranchRepository branchRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
    }

    @Override
    public ReservationResponseDTO createReservation(ReservationRequestDTO request, String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Access Denied: Only customers can create reservations.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(customer);

        Branch branch = branchRepository.findById(request.getBranchId());
        if (branch == null) {
            throw new ResourceNotFoundException("Branch not found with ID: " + request.getBranchId());
        }

        Reservation reservation = Reservation.builder()
                .customer(customer)
                .branch(branch)
                .partySize(request.getPartySize())
                .reservationDateTime(request.getReservationDateTime())
                .status(ReservationStatus.PENDING)
                .build();

        Reservation saved = reservationRepository.save(reservation);
        return mapToResponseDTO(saved);
    }

    @Override
    public List<ReservationResponseDTO> getCustomerReservations(String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new UnauthorizedVisitException("Access Denied: Only customers can view reservations.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(customer);

        return reservationRepository.findByCustomer(customer).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Reservation findById(UUID id) {
        return reservationRepository.findById(id);
    }

    @Override
    public ReservationResponseDTO updateReservationStatus(
            UUID reservationId, ReservationStatus newStatus, String userEmail) {
        if (userEmail == null || userEmail.isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Authentication required to update reservation status.");
        }

        User user = userRepository.findByEmail(userEmail);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + userEmail);
        }

        SecurityUtils.assertUserMatchesCurrentSub(user);

        Reservation reservation = reservationRepository.findById(reservationId);
        if (reservation == null) {
            throw new ResourceNotFoundException("Reservation not found with ID: " + reservationId);
        }

        // Anti-IDOR Ownership check: Only customer titular or branch staff can change reservation status
        String currentSub = SecurityUtils.getCurrentUserSub();
        boolean isCustomerOwner = SecurityUtils.isSameUser(reservation.getCustomer(), user, currentSub, userEmail);
        boolean isBranchManager = reservation.getBranch() != null
                && SecurityUtils.isSameUser(reservation.getBranch().getManager(), user, currentSub, userEmail);
        boolean isBrandOwner = reservation.getBranch() != null
                && reservation.getBranch().getBrand() != null
                && SecurityUtils.isSameUser(reservation.getBranch().getBrand().getOwner(), user, currentSub, userEmail);

        if (!isCustomerOwner && !isBranchManager && !isBrandOwner) {
            throw new AccessDeniedException("Access denied: You do not have permission to modify this reservation.");
        }

        Reservation updated = transitionStatus(reservation, newStatus);
        return mapToResponseDTO(updated);
    }

    @Override
    public Reservation transitionStatus(Reservation reservation, ReservationStatus newStatus) {
        if (reservation == null) {
            throw new ResourceNotFoundException("Reservation cannot be null");
        }
        ReservationStatus currentStatus = reservation.getStatus();
        if (currentStatus == newStatus) {
            return reservation;
        }

        // Validate lifecycle transitions
        boolean isValidTransition = switch (currentStatus) {
            case PENDING -> (newStatus == ReservationStatus.CONFIRMED || newStatus == ReservationStatus.CANCELLED);
            case CONFIRMED -> (newStatus == ReservationStatus.CANCELLED || newStatus == ReservationStatus.COMPLETED);
            case CANCELLED, COMPLETED -> false; // Terminal states
        };

        if (!isValidTransition) {
            throw new IllegalArgumentException(
                    String.format("Transición de estado inválida: no se puede pasar de %s a %s.", currentStatus, newStatus));
        }

        reservation.setStatus(newStatus);
        return reservationRepository.update(reservation);
    }

    private ReservationResponseDTO mapToResponseDTO(Reservation r) {
        return ReservationResponseDTO.builder()
                .id(r.getId())
                .branchId(r.getBranch() != null ? r.getBranch().getId() : null)
                .branchName(r.getBranch() != null ? r.getBranch().getName() : null)
                .customerId(r.getCustomer() != null ? r.getCustomer().getId() : null)
                .customerName(r.getCustomer() != null ? r.getCustomer().getFullName() : null)
                .partySize(r.getPartySize())
                .reservationDateTime(r.getReservationDateTime())
                .status(r.getStatus())
                .build();
    }
}
