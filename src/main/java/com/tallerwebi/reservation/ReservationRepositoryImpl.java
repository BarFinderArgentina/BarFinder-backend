package com.tallerwebi.reservation;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.user.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository("reservationRepository")
public class ReservationRepositoryImpl implements ReservationRepository {

    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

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
        return entityManager.createQuery(
                "SELECT r FROM Reservation r WHERE r.customer = :customer AND r.branch.deleted = false", Reservation.class)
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

    @Override
    public long sumActivePartySizeInWindow(Branch branch, LocalDateTime windowStart, LocalDateTime windowEnd) {
        Long total = entityManager.createQuery(
                "SELECT SUM(r.partySize) FROM Reservation r " +
                "WHERE r.branch = :branch " +
                "AND r.status IN (:statuses) " +
                "AND r.reservationDateTime > :windowStart " +
                "AND r.reservationDateTime < :windowEnd",
                Long.class)
                .setParameter("branch", branch)
                .setParameter("statuses", ACTIVE_STATUSES)
                .setParameter("windowStart", windowStart)
                .setParameter("windowEnd", windowEnd)
                .getSingleResult();
        return total != null ? total : 0L;
    }

    @Override
    public List<Reservation> findByBranch(Branch branch, LocalDateTime from, LocalDateTime toExclusive, ReservationStatus status) {
        StringBuilder jpql = new StringBuilder("SELECT r FROM Reservation r WHERE r.branch = :branch");
        if (from != null) {
            jpql.append(" AND r.reservationDateTime >= :from");
        }
        if (toExclusive != null) {
            jpql.append(" AND r.reservationDateTime < :toExclusive");
        }
        if (status != null) {
            jpql.append(" AND r.status = :status");
        }
        jpql.append(" ORDER BY r.reservationDateTime ASC");

        TypedQuery<Reservation> query = entityManager.createQuery(jpql.toString(), Reservation.class)
                .setParameter("branch", branch);
        if (from != null) {
            query.setParameter("from", from);
        }
        if (toExclusive != null) {
            query.setParameter("toExclusive", toExclusive);
        }
        if (status != null) {
            query.setParameter("status", status);
        }
        return query.getResultList();
    }

    @Override
    public long countFutureActiveByBranch(Branch branch, LocalDateTime now) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(r) FROM Reservation r " +
                "WHERE r.branch = :branch " +
                "AND r.status IN (:statuses) " +
                "AND r.reservationDateTime > :now",
                Long.class)
                .setParameter("branch", branch)
                .setParameter("statuses", ACTIVE_STATUSES)
                .setParameter("now", now)
                .getSingleResult();
        return count != null ? count : 0L;
    }
}
