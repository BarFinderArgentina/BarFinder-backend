package com.tallerwebi.visit;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.user.Customer;

import java.util.List;
import java.util.UUID;

public interface VisitRepository {
    Visit save(Visit visit);
    Visit update(Visit visit);
    Visit findById(UUID id);
    List<Visit> findByCustomer(Customer customer);
    Visit findActiveByCustomerAndBranch(Customer customer, Branch branch);
    Visit findActiveByCustomer(Customer customer, UUID branchId);
}

