package com.tallerwebi.branch;

import com.tallerwebi.brand.Brand;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository("branchRepository")
public class BranchRepositoryImpl implements BranchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Branch save(Branch branch) {
        entityManager.persist(branch);
        return branch;
    }

    @Override
    public Branch update(Branch branch) {
        return entityManager.merge(branch);
    }

    @Override
    public Branch findById(UUID id) {
        return entityManager.find(Branch.class, id);
    }

    @Override
    public List<Branch> findAll() {
        return entityManager.createQuery("SELECT b FROM Branch b", Branch.class).getResultList();
    }

    @Override
    public List<Branch> findByBrand(Brand brand) {
        return entityManager.createQuery("SELECT b FROM Branch b WHERE b.brand = :brand", Branch.class)
                .setParameter("brand", brand)
                .getResultList();
    }

    @Override
    public List<Branch> findByManager(com.tallerwebi.user.Manager manager) {
        if (manager == null) {
            return new java.util.ArrayList<>();
        }
        return entityManager.createQuery("SELECT b FROM Branch b WHERE b.manager = :manager", Branch.class)
                .setParameter("manager", manager)
                .getResultList();
    }

    @Override
    public MenuItem findMenuItemById(UUID id) {
        return entityManager.find(MenuItem.class, id);
    }

    @Override
    public MenuItem findMenuItemByIdWithLock(UUID id) {
        return entityManager.find(MenuItem.class, id, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
    }

    @Override
    public MenuItem updateMenuItem(MenuItem menuItem) {
        return entityManager.merge(menuItem);
    }

    @Override
    public Branch findByQrToken(String qrToken) {
        if (qrToken == null || qrToken.isBlank()) {
            return null;
        }
        List<Branch> list = entityManager.createQuery(
                "SELECT b FROM Branch b WHERE b.qrToken = :qrToken", Branch.class)
                .setParameter("qrToken", qrToken)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }
}
