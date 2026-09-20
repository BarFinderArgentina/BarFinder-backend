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
}
