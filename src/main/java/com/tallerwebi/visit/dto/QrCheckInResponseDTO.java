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
public class QrCheckInResponseDTO {

    private UUID visitId;
    private UUID branchId;
    private String branchName;
    private VisitOrigin origin;
    private VisitStatus status;
    private UUID reservationId;
    private LocalDateTime visitDate;
    private boolean alreadyCheckedIn;
}
