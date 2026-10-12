package com.tallerwebi.visit;

import com.tallerwebi.user.Customer;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service("visitService")
@Transactional
public class VisitServiceImpl implements VisitService {

    private final VisitRepository visitRepository;
    private final UserRepository userRepository;

    @Autowired
    public VisitServiceImpl(VisitRepository visitRepository, UserRepository userRepository) {
        this.visitRepository = visitRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Visit recordVisit(Visit visit, String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new RuntimeException("Access Denied: Only customers can record visits.");
        }
        visit.setCustomer(customer);
        visit.setStatus(VisitStatus.ACTIVE);
        return visitRepository.save(visit);
    }

    @Override
    public List<Visit> getCustomerVisits(String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new RuntimeException("Access Denied: Only customers can view visits.");
        }
        return visitRepository.findByCustomer(customer);
    }

    @Override
    public Visit findById(UUID id) {
        return visitRepository.findById(id);
    }
}
