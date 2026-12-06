package com.tallerwebi.branch;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.shared.Schedule;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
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
        Branch branch = entityManager.find(Branch.class, id);
        if (branch != null && Boolean.TRUE.equals(branch.getDeleted())) {
            return null;
        }
        return branch;
    }

    @Override
    public Branch findByIdForUpdate(UUID id) {
        List<Branch> list = entityManager.createQuery(
                "SELECT b FROM Branch b WHERE b.id = :id AND b.deleted = false", Branch.class)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Branch> findAll() {
        return entityManager.createQuery("SELECT b FROM Branch b WHERE b.deleted = false", Branch.class).getResultList();
    }

    @Override
    public List<Branch> findByBrand(Brand brand) {
        return entityManager.createQuery("SELECT b FROM Branch b WHERE b.brand = :brand AND b.deleted = false", Branch.class)
                .setParameter("brand", brand)
                .getResultList();
    }

    @Override
    public List<Branch> findByManager(com.tallerwebi.user.Manager manager) {
        if (manager == null) {
            return new java.util.ArrayList<>();
        }
        return entityManager.createQuery("SELECT b FROM Branch b WHERE b.manager = :manager AND b.deleted = false", Branch.class)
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
                "SELECT b FROM Branch b WHERE b.qrToken = :qrToken AND b.deleted = false", Branch.class)
                .setParameter("qrToken", qrToken)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Schedule> findSchedulesByBranch(Branch branch) {
        if (branch == null) {
            return new ArrayList<>();
        }
        return entityManager.createQuery(
                "SELECT s FROM Schedule s WHERE s.branch = :branch", Schedule.class)
                .setParameter("branch", branch)
                .getResultList();
    }

    @Override
    public Schedule saveSchedule(Schedule schedule) {
        entityManager.persist(schedule);
        return schedule;
    }

    @Override
    public void deleteSchedulesByBranch(Branch branch) {
        if (branch == null) {
            return;
        }
        entityManager.createQuery("DELETE FROM Schedule s WHERE s.branch = :branch")
                .setParameter("branch", branch)
                .executeUpdate();
    }
}
