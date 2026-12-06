package com.tallerwebi.reservation.dto;

import com.tallerwebi.reservation.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateReservationStatusRequestDTO {

    @NotNull(message = "El nuevo estado de la reserva es obligatorio")
    private String status;

    public ReservationStatus parseStatus() {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("El estado no puede ser nulo ni vacío.");
        }
        String normalized = status.trim().toUpperCase();
        return switch (normalized) {
            case "PENDING", "PENDIENTE" -> ReservationStatus.PENDING;
            case "CONFIRMED", "CONFIRMADA" -> ReservationStatus.CONFIRMED;
            case "CANCELLED", "CANCELADA" -> ReservationStatus.CANCELLED;
            case "COMPLETED", "COMPLETADA" -> ReservationStatus.COMPLETED;
            default -> throw new IllegalArgumentException("Estado de reserva inválido: " + status);
        };
    }
}
