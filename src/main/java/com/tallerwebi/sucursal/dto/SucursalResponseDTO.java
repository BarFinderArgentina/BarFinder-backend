package com.tallerwebi.sucursal.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * DTO de salida para representar una Sucursal en las respuestas JSON de la API.
 * <p>
 * La capa de servicio construye este objeto a partir de la entidad {@code Sucursal},
 * exponiendo únicamente los campos necesarios para el cliente (frontend / mobile).
 * Nunca se expone la entidad JPA directamente.
 */
public class SucursalResponseDTO {

    private UUID id;
    private String nombre;
    private Long capacidad;
    private boolean aceptaReservas;
    private List<String> vibeTags = new ArrayList<>();

    // ── Encargado ──────────────────────────────────────────
    private String emailEncargado;
    private String nombreEncargado;

    // ── Ubicación ──────────────────────────────────────────
    private String direccionTexto;
    private String localidad;
    private Double latitud;
    private Double longitud;

    public SucursalResponseDTO() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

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

    public String getNombreEncargado() { return nombreEncargado; }
    public void setNombreEncargado(String nombreEncargado) { this.nombreEncargado = nombreEncargado; }

    public String getDireccionTexto() { return direccionTexto; }
    public void setDireccionTexto(String direccionTexto) { this.direccionTexto = direccionTexto; }

    public String getLocalidad() { return localidad; }
    public void setLocalidad(String localidad) { this.localidad = localidad; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
}
