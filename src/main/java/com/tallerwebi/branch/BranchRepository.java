package com.tallerwebi.branch;

import com.tallerwebi.brand.Brand;

import java.util.List;
import java.util.UUID;

public interface BranchRepository {
    Branch save(Branch branch);
    Branch update(Branch branch);
    Branch findById(UUID id);
    List<Branch> findAll();
    List<Branch> findByBrand(Brand brand);
    List<Branch> findByManager(com.tallerwebi.user.Manager manager);
    MenuItem findMenuItemById(UUID id);
    MenuItem findMenuItemByIdWithLock(UUID id);
    MenuItem updateMenuItem(MenuItem menuItem);
    Branch findByQrToken(String qrToken);
}
