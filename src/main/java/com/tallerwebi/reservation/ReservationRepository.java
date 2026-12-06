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

    /**
     * Lists the reservations of a customer, excluding those of logically deleted branches.
     */
    List<Reservation> findByCustomer(Customer customer);

    List<Reservation> findApplicableReservations(Customer customer, Branch branch, LocalDateTime startWindow, LocalDateTime endWindow);

    /**
     * Sums the party size of the PENDING and CONFIRMED reservations of a branch whose date/time falls strictly
     * between {@code windowStart} and {@code windowEnd}. Returns 0 when there are none.
     */
    long sumActivePartySizeInWindow(Branch branch, LocalDateTime windowStart, LocalDateTime windowEnd);

    /**
     * Lists the reservations of a branch ordered by date/time ascending. Every filter is optional (null = no filter):
     * {@code from} inclusive, {@code toExclusive} exclusive, and {@code status}.
     */
    List<Reservation> findByBranch(Branch branch, LocalDateTime from, LocalDateTime toExclusive, ReservationStatus status);

    /**
     * Counts the PENDING and CONFIRMED reservations of a branch scheduled strictly after {@code now}.
     */
    long countFutureActiveByBranch(Branch branch, LocalDateTime now);
}
