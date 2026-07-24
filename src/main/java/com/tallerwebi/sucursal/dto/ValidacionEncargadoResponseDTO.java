package com.tallerwebi.sucursal.dto;

/**
 * DTO de salida para el endpoint de validación de encargado.
 * Reemplaza el antiguo {@code Map<String, Object>} retornado por
 * {@code ControladorSucursal#validarEncargadoApi}.
 */
public class ValidacionEncargadoResponseDTO {

    private boolean valido;
    private String mensaje;

    public ValidacionEncargadoResponseDTO() {
    }

    public ValidacionEncargadoResponseDTO(boolean valido, String mensaje) {
        this.valido = valido;
        this.mensaje = mensaje;
    }

    public boolean isValido() { return valido; }
    public void setValido(boolean valido) { this.valido = valido; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
