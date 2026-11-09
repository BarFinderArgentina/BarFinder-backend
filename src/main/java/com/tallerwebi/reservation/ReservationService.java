package com.tallerwebi.reservation;

import com.tallerwebi.reservation.dto.ReservationResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ReservationService {
    Reservation createReservation(Reservation reservation, String customerEmail);
    List<Reservation> getCustomerReservations(String customerEmail);
    Reservation findById(UUID id);
    ReservationResponseDTO updateReservationStatus(UUID reservationId, ReservationStatus newStatus, String userEmail);
    Reservation transitionStatus(Reservation reservation, ReservationStatus newStatus);
}

