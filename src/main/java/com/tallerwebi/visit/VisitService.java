package com.tallerwebi.visit;

import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.ScanQrRequestDTO;
import com.tallerwebi.visit.dto.VisitRequestDTO;
import com.tallerwebi.visit.dto.VisitResponseDTO;

import java.util.List;
import java.util.UUID;

public interface VisitService {
    VisitResponseDTO recordVisit(VisitRequestDTO request, String customerEmail);
    List<VisitResponseDTO> getCustomerVisits(String customerEmail);
    Visit findById(UUID id);

    QrCheckInResponseDTO checkInWithQr(ScanQrRequestDTO request, String customerEmail);
    QrCheckInResponseDTO getActiveVisit(String customerEmail, UUID branchId);
    QrCheckInResponseDTO completeVisit(UUID visitId, String customerEmail);
}
