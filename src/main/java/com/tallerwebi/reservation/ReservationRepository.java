package com.tallerwebi.reservation;

import com.tallerwebi.user.Customer;

import java.util.List;
import java.util.UUID;

public interface ReservationRepository {
    Reservation save(Reservation reservation);
    Reservation findById(UUID id);
    List<Reservation> findByCustomer(Customer customer);
}
