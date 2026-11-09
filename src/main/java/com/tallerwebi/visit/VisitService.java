package com.tallerwebi.visit;

import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.ScanQrRequestDTO;

import java.util.List;
import java.util.UUID;

public interface VisitService {
    Visit recordVisit(Visit visit, String customerEmail);
    List<Visit> getCustomerVisits(String customerEmail);
    Visit findById(UUID id);

    QrCheckInResponseDTO checkInWithQr(ScanQrRequestDTO request, String customerEmail);
    QrCheckInResponseDTO getActiveVisit(String customerEmail, UUID branchId);
    QrCheckInResponseDTO completeVisit(UUID visitId, String customerEmail);
}

