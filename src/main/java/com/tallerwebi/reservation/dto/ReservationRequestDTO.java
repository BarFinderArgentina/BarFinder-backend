package com.tallerwebi.reservation.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class ReservationRequestDTO {

    @NotNull(message = "El ID de la sucursal es obligatorio")
    @JsonAlias({"branchId", "idSucursal", "sucursalId"})
    private UUID branchId;

    @NotNull(message = "La cantidad de personas es obligatoria")
    @Positive(message = "La cantidad de personas debe ser mayor a cero")
    @JsonAlias({"partySize", "cantidadPersonas", "guestCount"})
    private Integer partySize;

    @NotNull(message = "La fecha y hora de la reserva son obligatorias")
    @Future(message = "La fecha y hora de la reserva deben ser futuras")
    @JsonAlias({"reservationDateTime", "fechaHora", "reservationDate"})
    private LocalDateTime reservationDateTime;
}
