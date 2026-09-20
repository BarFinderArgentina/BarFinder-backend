package com.tallerwebi.sucursal.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO de entrada para crear o editar una Sucursal.
 * <p>
 * Reemplaza al antiguo {@code SucursalViewModel} que vivía en la capa de presentación
 * y era importado inapropiadamente por la capa de dominio.
 * <p>
 * El cliente REST envía este objeto serializado en JSON en el body del request.
 */
public class SucursalRequestDTO {

    // ── Datos básicos ──────────────────────────────────────
    private String nombre;
    private Long capacidad;
    private boolean aceptaReservas;
    private List<String> vibeTags = new ArrayList<>();

    // ── Encargado (opcional al crear, se asigna por email) ─
    private String emailEncargado;

    // ── Ubicación (aplanada desde el input del mapa) ───────
    private String direccionTexto;
    private String localidad;
    private Double latitud;
    private Double longitud;

    public SucursalRequestDTO() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Long getCapacidad() { return capacidad; }
    public void setCapacidad(Long capacidad) { this.capacidad = capacidad; }

    public boolean isAceptaReservas() { return aceptaReservas; }
    public void setAceptaReservas(boolean aceptaReservas) { this.aceptaReservas = aceptaReservas; }

    public List<String> getVibeTags() { return vibeTags; }
    public void setVibeTags(List<String> vibeTags) { this.vibeTags = vibeTags; }

    public String getEmailEncargado() { return emailEncargado; }
    public void setEmailEncargado(String emailEncargado) { this.emailEncargado = emailEncargado; }

    public String getDireccionTexto() { return direccionTexto; }
    public void setDireccionTexto(String direccionTexto) { this.direccionTexto = direccionTexto; }

    public String getLocalidad() { return localidad; }
    public void setLocalidad(String localidad) { this.localidad = localidad; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
}
