package com.tallerwebi.reservation;

import java.util.List;
import java.util.UUID;

public interface ReservationService {
    Reservation createReservation(Reservation reservation, String customerEmail);
    List<Reservation> getCustomerReservations(String customerEmail);
    Reservation findById(UUID id);
}
