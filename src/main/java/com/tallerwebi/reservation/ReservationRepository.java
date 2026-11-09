package com.tallerwebi.reservation;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.user.Customer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ReservationRepository {
    Reservation save(Reservation reservation);
    Reservation update(Reservation reservation);
    Reservation findById(UUID id);
    List<Reservation> findByCustomer(Customer customer);
    List<Reservation> findApplicableReservations(Customer customer, Branch branch, LocalDateTime startWindow, LocalDateTime endWindow);
}

