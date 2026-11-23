package com.tallerwebi.brand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for {@code PUT /api/v1/brands/me}. Only the editable profile fields are accepted
 * (no id / owner binding), which prevents Mass Assignment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateBrandRequestDTO {

    @NotBlank(message = "El nombre de la marca es obligatorio")
    @Size(max = 255, message = "El nombre de la marca no puede superar los 255 caracteres")
    private String name;

    @Size(max = 500, message = "La URL del logo no puede superar los 500 caracteres")
    @Pattern(regexp = "^https?://\\S+$", message = "El logo debe ser una URL http(s) válida")
    private String logoUrl;

    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
    private String description;
}
