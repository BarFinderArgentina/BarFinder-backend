package com.tallerwebi.shared;

import jakarta.persistence.*;

/**
 * Clase base para direcciones físicas.
 * Usa JOINED inheritance para que DireccionSucursal y DireccionUsuario
 * tengan sus propias tablas con FK a esta.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "direccion_texto", nullable = false)
    private String direccionTexto;

    @Column(nullable = false)
    private String localidad;

    @Column(nullable = false)
    private double latitud;

    @Column(nullable = false)
    private double longitud;

    public Direccion() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDireccionTexto() { return direccionTexto; }
    public void setDireccionTexto(String direccionTexto) { this.direccionTexto = direccionTexto; }

    public String getLocalidad() { return localidad; }
    public void setLocalidad(String localidad) { this.localidad = localidad; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }
}
