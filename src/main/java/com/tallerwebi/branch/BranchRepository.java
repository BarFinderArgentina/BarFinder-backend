package com.tallerwebi.branch;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.shared.Schedule;

import java.util.List;
import java.util.UUID;

public interface BranchRepository {
    Branch save(Branch branch);
    Branch update(Branch branch);

    /**
     * Finds a branch by ID. Logically deleted branches are never returned (null).
     */
    Branch findById(UUID id);

    /**
     * Finds a non-deleted branch by ID acquiring a pessimistic write lock (SELECT ... FOR UPDATE),
     * used to serialize concurrent reservation creation and branch deletion.
     */
    Branch findByIdForUpdate(UUID id);

    List<Branch> findAll();
    List<Branch> findByBrand(Brand brand);
    List<Branch> findByManager(com.tallerwebi.user.Manager manager);
    MenuItem findMenuItemById(UUID id);
    MenuItem findMenuItemByIdWithLock(UUID id);
    MenuItem updateMenuItem(MenuItem menuItem);
    Branch findByQrToken(String qrToken);

    List<Schedule> findSchedulesByBranch(Branch branch);
    Schedule saveSchedule(Schedule schedule);
    void deleteSchedulesByBranch(Branch branch);
}
