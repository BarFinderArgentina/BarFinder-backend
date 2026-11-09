package com.tallerwebi.reservation;

import com.tallerwebi.user.Customer;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service("reservationService")
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    @Autowired
    public ReservationServiceImpl(ReservationRepository reservationRepository, UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Reservation createReservation(Reservation reservation, String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new RuntimeException("Access Denied: Only customers can create reservations.");
        }
        reservation.setCustomer(customer);
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> getCustomerReservations(String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new RuntimeException("Access Denied: Only customers can view reservations.");
        }
        return reservationRepository.findByCustomer(customer);
    }

    @Override
    public Reservation findById(UUID id) {
        return reservationRepository.findById(id);
    }

    @Override
    public com.tallerwebi.reservation.dto.ReservationResponseDTO updateReservationStatus(
            UUID reservationId, ReservationStatus newStatus, String userEmail) {
        if (userEmail == null || userEmail.isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Authentication required to update reservation status.");
        }

        User user = userRepository.findByEmail(userEmail);
        if (user == null) {
            throw new com.tallerwebi.shared.exception.ResourceNotFoundException("User not found with email: " + userEmail);
        }

        Reservation reservation = reservationRepository.findById(reservationId);
        if (reservation == null) {
            throw new com.tallerwebi.shared.exception.ResourceNotFoundException("Reservation not found with ID: " + reservationId);
        }

        Reservation updated = transitionStatus(reservation, newStatus);
        return mapToResponseDTO(updated);
    }

    @Override
    public Reservation transitionStatus(Reservation reservation, ReservationStatus newStatus) {
        if (reservation == null) {
            throw new com.tallerwebi.shared.exception.ResourceNotFoundException("Reservation cannot be null");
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

    private com.tallerwebi.reservation.dto.ReservationResponseDTO mapToResponseDTO(Reservation r) {
        return com.tallerwebi.reservation.dto.ReservationResponseDTO.builder()
                .id(r.getId())
                .branchId(r.getBranch() != null ? r.getBranch().getId() : null)
                .branchName(r.getBranch() != null ? r.getBranch().getName() : null)
                .customerId(r.getCustomer() != null ? r.getCustomer().getId() : null)
                .customerName(r.getCustomer() != null ? r.getCustomer().getName() : null)
                .partySize(r.getPartySize())
                .reservationDateTime(r.getReservationDateTime())
                .status(r.getStatus())
                .build();
    }
}
