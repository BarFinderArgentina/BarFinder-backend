package com.tallerwebi.fidelizacion;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad que registra el canje de una Recompensa por parte de un Cliente en una Sucursal.
 */
@Entity
@Table(name = "canje")
public class Canje {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "id_cliente", nullable = false)
    private UUID idCliente;

    @Column(name = "id_sucursal", nullable = false)
    private UUID idSucursal;

    @Column(name = "id_recompensa", nullable = false)
    private UUID idRecompensa;

    @Column(name = "fecha_canje", nullable = false)
    private LocalDateTime fechaCanje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCanje estado;

    public Canje() {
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

    public UUID getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(UUID idCliente) {
        this.idCliente = idCliente;
    }

    public UUID getIdSucursal() {
        return idSucursal;
    }

    public void setIdSucursal(UUID idSucursal) {
        this.idSucursal = idSucursal;
    }

    public UUID getIdRecompensa() {
        return idRecompensa;
    }

    public void setIdRecompensa(UUID idRecompensa) {
        this.idRecompensa = idRecompensa;
    }

    public LocalDateTime getFechaCanje() {
        return fechaCanje;
    }

    public void setFechaCanje(LocalDateTime fechaCanje) {
        this.fechaCanje = fechaCanje;
    }

    public EstadoCanje getEstado() {
        return estado;
    }

    public void setEstado(EstadoCanje estado) {
        this.estado = estado;
    }
}
