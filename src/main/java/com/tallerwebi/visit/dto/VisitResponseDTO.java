package com.tallerwebi.visit.dto;

import com.tallerwebi.visit.VisitOrigin;
import com.tallerwebi.visit.VisitStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitResponseDTO {

    private UUID id;
    private UUID branchId;
    private String branchName;
    private UUID customerId;
    private String customerName;
    private UUID reservationId;
    private VisitOrigin origin;
    private VisitStatus status;
    private LocalDateTime visitDate;
    private Boolean penaltyApplied;
}
