package com.tallerwebi.sucursal.dto;

import java.util.UUID;

/**
 * DTO de salida para representar un ítem del menú de una Sucursal.
 * <p>
 * Reemplaza al ad-hoc {@code Map<String, Object>} que se construía manualmente
 * en el antiguo {@code ControladorSucursal#obtenerMenuJSON}.
 */
public class MenuItemResponseDTO {

    private UUID itemMenuId;
    private String nombre;
    private String categoria;    // Ej: "COMIDA - HAMBURGUESA"
    private double precio;
    private boolean activo;
    private double promedio;     // Puntuación promedio de ratings

    public MenuItemResponseDTO() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public UUID getItemMenuId() { return itemMenuId; }
    public void setItemMenuId(UUID itemMenuId) { this.itemMenuId = itemMenuId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public double getPromedio() { return promedio; }
    public void setPromedio(double promedio) { this.promedio = promedio; }
}
