package com.tallerwebi.visit;

import java.util.List;
import java.util.UUID;

public interface VisitService {
    Visit recordVisit(Visit visit, String customerEmail);
    List<Visit> getCustomerVisits(String customerEmail);
    Visit findById(UUID id);
}
