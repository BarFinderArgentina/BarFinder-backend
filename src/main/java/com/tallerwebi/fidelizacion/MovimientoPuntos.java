package com.tallerwebi.fidelizacion;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad que registra cada movimiento de puntos asociado a un Cliente.
 * Puede originarse en una Visita (idVisita) o en otra acción (motivo).
 */
@Entity
@Table(name = "movimiento_puntos")
public class MovimientoPuntos {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "id_cliente", nullable = false)
    private UUID idCliente;

    @Column(name = "id_visita")
    private UUID idVisita;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "fecha_movimiento", nullable = false)
    private LocalDateTime fechaMovimiento;

    @Column(nullable = false)
    private String motivo;

    @Column(name = "saldo_resultante", nullable = false)
    private Integer saldoResultante;

    public MovimientoPuntos() {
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

    public UUID getIdVisita() {
        return idVisita;
    }

    public void setIdVisita(UUID idVisita) {
        this.idVisita = idVisita;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDateTime getFechaMovimiento() {
        return fechaMovimiento;
    }

    public void setFechaMovimiento(LocalDateTime fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Integer getSaldoResultante() {
        return saldoResultante;
    }

    public void setSaldoResultante(Integer saldoResultante) {
        this.saldoResultante = saldoResultante;
    }
}
