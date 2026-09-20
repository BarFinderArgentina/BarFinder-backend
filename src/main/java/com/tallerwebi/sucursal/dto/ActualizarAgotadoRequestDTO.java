package com.tallerwebi.sucursal.dto;

/**
 * DTO de entrada para actualizar el estado de disponibilidad / pausa de venta (agotado)
 * de un ítem de menú de sucursal por parte del Encargado o Dueño.
 */
public class ActualizarAgotadoRequestDTO {

    private boolean agotado;

    public ActualizarAgotadoRequestDTO() {
    }

    public ActualizarAgotadoRequestDTO(boolean agotado) {
        this.agotado = agotado;
    }

    public boolean isAgotado() {
        return agotado;
    }

    public void setAgotado(boolean agotado) {
        this.agotado = agotado;
    }
}
