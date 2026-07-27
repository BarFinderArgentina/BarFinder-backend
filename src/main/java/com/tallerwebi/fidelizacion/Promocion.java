package com.tallerwebi.fidelizacion;

import jakarta.persistence.*;

import java.time.LocalTime;
import java.util.UUID;

/**
 * Entidad que representa una Promoción activa en una Sucursal.
 */
@Entity
@Table(name = "promocion")
public class Promocion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "id_sucursal", nullable = false)
    private UUID idSucursal;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPromocion tipo;

    /**
     * Días de la semana en que aplica la promoción, ej: "LUNES,MIERCOLES,VIERNES".
     */
    @Column(name = "dias_activa")
    private String diasActiva;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    public Promocion() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getIdSucursal() {
        return idSucursal;
    }

    public void setIdSucursal(UUID idSucursal) {
        this.idSucursal = idSucursal;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoPromocion getTipo() {
        return tipo;
    }

    public void setTipo(TipoPromocion tipo) {
        this.tipo = tipo;
    }

    public String getDiasActiva() {
        return diasActiva;
    }

    public void setDiasActiva(String diasActiva) {
        this.diasActiva = diasActiva;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }
}
