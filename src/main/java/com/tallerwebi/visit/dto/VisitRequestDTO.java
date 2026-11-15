package com.tallerwebi.visit.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.tallerwebi.visit.VisitOrigin;
import jakarta.validation.constraints.NotNull;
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
public class VisitRequestDTO {

    @NotNull(message = "El ID de la sucursal es obligatorio")
    @JsonAlias({"branchId", "idSucursal", "sucursalId"})
    private UUID branchId;

    @JsonAlias({"origin", "origen"})
    private VisitOrigin origin;

    @JsonAlias({"reservationId", "idReserva", "reservaId"})
    private UUID reservationId;

    @JsonAlias({"visitDate", "fechaVisita", "fecha"})
    private LocalDateTime visitDate;
}
