package com.tallerwebi.reservation.dto;

import com.tallerwebi.reservation.ReservationStatus;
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
public class ReservationResponseDTO {

    private UUID id;
    private UUID branchId;
    private String branchName;
    private UUID customerId;
    private String customerName;
    private Integer partySize;
    private LocalDateTime reservationDateTime;
    private ReservationStatus status;

    // Compatibility getters for frontend
    public Integer getGuestCount() {
        return partySize;
    }

    public LocalDateTime getReservationDate() {
        return reservationDateTime;
    }
}
