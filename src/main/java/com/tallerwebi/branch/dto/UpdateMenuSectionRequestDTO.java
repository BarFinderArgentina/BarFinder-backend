package com.tallerwebi.branch.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateMenuSectionRequestDTO {

    @NotBlank(message = "El nombre de la sección es obligatorio")
    private String name;

    private Integer orderIndex;
}
