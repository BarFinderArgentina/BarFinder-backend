package com.tallerwebi.sucursal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultadoBusquedaItemDTO {
    private UUID idSucursal;
    private String nombreSucursal;
    private String direccion;
    private String localidad;
    private String imagenUrl;
    private UUID idItem;
    private String nombreItem;
    private String descripcionItem;
    private Double precioItem;
    private Double promedioItem;
    private Double promedioSucursal;
}
