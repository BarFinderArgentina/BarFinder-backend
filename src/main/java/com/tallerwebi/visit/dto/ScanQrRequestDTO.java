package com.tallerwebi.visit.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScanQrRequestDTO {

    @NotBlank(message = "El contenido del código QR es obligatorio")
    private String qrData;
}
