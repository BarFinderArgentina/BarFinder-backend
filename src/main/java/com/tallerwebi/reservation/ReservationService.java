package com.tallerwebi.reservation;

import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.reservation.dto.ReservationRequestDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ReservationService {
    ReservationResponseDTO createReservation(ReservationRequestDTO request, String customerEmail);
    List<ReservationResponseDTO> getCustomerReservations(String customerEmail);

    /**
     * Lists the reservations of a branch (chronological order) for its owner or assigned manager.
     *
     * @param date   optional: only reservations scheduled on that day
     * @param status optional: only reservations in that status
     */
    List<ReservationResponseDTO> getBranchReservations(UUID branchId, LocalDate date, ReservationStatus status, String userEmail);

    /**
     * Returns a reservation to its titular customer, the brand owner or the branch manager (Anti-IDOR).
     */
    ReservationResponseDTO getReservationById(UUID reservationId, String userEmail);

    Reservation findById(UUID id);
    ReservationResponseDTO updateReservationStatus(UUID reservationId, ReservationStatus newStatus, String userEmail);
    Reservation transitionStatus(Reservation reservation, ReservationStatus newStatus);
}
