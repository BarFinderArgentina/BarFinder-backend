package com.tallerwebi.branch.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateStockRequestDTO {

    @NotNull(message = "El estado de stock es obligatorio")
    private Boolean outOfStock;
}
