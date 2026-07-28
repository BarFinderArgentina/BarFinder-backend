package com.tallerwebi.sucursal.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * DTO de entrada para guardar la configuración completa del menú de una Sucursal.
 * <p>
 * El cliente envía este objeto cuando el Dueño guarda los precios y activaciones
 * de los ítems en el menú de una sucursal específica.
 * Reemplaza el antiguo {@code EdicionMenuViewModel}.
 */
public class MenuEdicionRequestDTO {

    private UUID sucursalId;

    /**
     * Lista de ítems con su precio y estado de activación definidos por el Dueño.
     */
    private List<MenuItemEdicionDTO> items = new ArrayList<>();

    public MenuEdicionRequestDTO() {
    }

    public UUID getSucursalId() { return sucursalId; }
    public void setSucursalId(UUID sucursalId) { this.sucursalId = sucursalId; }

    public List<MenuItemEdicionDTO> getItems() { return items; }
    public void setItems(List<MenuItemEdicionDTO> items) { this.items = items; }

    // ── Inner DTO para cada fila del formulario ────────────

    public static class MenuItemEdicionDTO {
        private UUID itemId;
        private double precio;
        private boolean activo;

        public UUID getItemId() { return itemId; }
        public void setItemId(UUID itemId) { this.itemId = itemId; }

        public double getPrecio() { return precio; }
        public void setPrecio(double precio) { this.precio = precio; }

        public boolean isActivo() { return activo; }
        public void setActivo(boolean activo) { this.activo = activo; }
    }
}
