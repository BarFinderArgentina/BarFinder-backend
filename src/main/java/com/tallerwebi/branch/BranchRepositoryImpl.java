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
    public List<MenuItem> findMenuByBranch(UUID branchId) {
        return entityManager.createQuery(
                "SELECT mi FROM MenuItem mi " +
                "JOIN mi.menuSection ms " +
                "JOIN ms.menu m " +
                "WHERE m.branch.id = :branchId", MenuItem.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }

    @Override
    public List<MenuItem> searchByProductOrderedByRating(String query) {
        String pattern = "%" + query.toLowerCase() + "%";
        return entityManager.createQuery(
                "SELECT mi FROM MenuItem mi " +
                "JOIN FETCH mi.product p " +
                "JOIN FETCH mi.menuSection ms " +
                "JOIN FETCH ms.menu m " +
                "JOIN FETCH m.branch b " +
                "WHERE (LOWER(p.name) LIKE :pattern OR LOWER(p.description) LIKE :pattern) " +
                "AND mi.active = true AND mi.available = true " +
                "ORDER BY COALESCE(mi.averageRating, 0.0) DESC, b.name ASC",
                MenuItem.class)
                .setParameter("pattern", pattern)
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
