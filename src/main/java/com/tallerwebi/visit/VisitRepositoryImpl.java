package com.tallerwebi.visit;

import com.tallerwebi.user.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository("visitRepository")
public class VisitRepositoryImpl implements VisitRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Visit save(Visit visit) {
        entityManager.persist(visit);
        return visit;
    }

    @Override
    public Visit findById(UUID id) {
        return entityManager.find(Visit.class, id);
    }

    @Override
    public List<Visit> findByCustomer(Customer customer) {
        return entityManager.createQuery("SELECT v FROM Visit v WHERE v.customer = :customer", Visit.class)
                .setParameter("customer", customer)
                .getResultList();
    }
}
