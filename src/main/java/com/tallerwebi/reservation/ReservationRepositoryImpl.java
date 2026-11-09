package com.tallerwebi.reservation;

import com.tallerwebi.user.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository("reservationRepository")
public class ReservationRepositoryImpl implements ReservationRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Reservation save(Reservation reservation) {
        entityManager.persist(reservation);
        return reservation;
    }

    @Override
    public Reservation findById(UUID id) {
        return entityManager.find(Reservation.class, id);
    }

    @Override
    public List<Reservation> findByCustomer(Customer customer) {
        return entityManager.createQuery("SELECT r FROM Reservation r WHERE r.customer = :customer", Reservation.class)
                .setParameter("customer", customer)
                .getResultList();
    }

    @Override
    public Reservation update(Reservation reservation) {
        return entityManager.merge(reservation);
    }

    @Override
    public List<Reservation> findApplicableReservations(
            Customer customer,
            com.tallerwebi.branch.Branch branch,
            java.time.LocalDateTime startWindow,
            java.time.LocalDateTime endWindow) {
        return entityManager.createQuery(
                "SELECT r FROM Reservation r " +
                "WHERE r.customer = :customer " +
                "AND r.branch = :branch " +
                "AND r.status IN (:statuses) " +
                "AND r.reservationDateTime >= :startWindow " +
                "AND r.reservationDateTime <= :endWindow " +
                "ORDER BY r.reservationDateTime ASC",
                Reservation.class)
                .setParameter("customer", customer)
                .setParameter("branch", branch)
                .setParameter("statuses", List.of(ReservationStatus.CONFIRMED, ReservationStatus.PENDING))
                .setParameter("startWindow", startWindow)
                .setParameter("endWindow", endWindow)
                .getResultList();
    }
}
