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

    @Override
    public Visit update(Visit visit) {
        return entityManager.merge(visit);
    }

    @Override
    public Visit findActiveByCustomerAndBranch(Customer customer, com.tallerwebi.branch.Branch branch) {
        List<Visit> list = entityManager.createQuery(
                "SELECT v FROM Visit v WHERE v.customer = :customer AND v.branch = :branch AND v.status = :status ORDER BY v.visitDate DESC",
                Visit.class)
                .setParameter("customer", customer)
                .setParameter("branch", branch)
                .setParameter("status", VisitStatus.ACTIVE)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public Visit findActiveByCustomer(Customer customer, UUID branchId) {
        if (branchId != null) {
            List<Visit> list = entityManager.createQuery(
                    "SELECT v FROM Visit v WHERE v.customer = :customer AND v.branch.id = :branchId AND v.status = :status ORDER BY v.visitDate DESC",
                    Visit.class)
                    .setParameter("customer", customer)
                    .setParameter("branchId", branchId)
                    .setParameter("status", VisitStatus.ACTIVE)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } else {
            List<Visit> list = entityManager.createQuery(
                    "SELECT v FROM Visit v WHERE v.customer = :customer AND v.status = :status ORDER BY v.visitDate DESC",
                    Visit.class)
                    .setParameter("customer", customer)
                    .setParameter("status", VisitStatus.ACTIVE)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        }
    }
}
