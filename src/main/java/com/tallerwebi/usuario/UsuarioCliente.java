package com.tallerwebi.usuario;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Subentidad que representa al Cliente (usuario final) de la plataforma.
 * Extiende de Usuario usando la estrategia JOINED TABLE.
 */
@Entity
@PrimaryKeyJoinColumn(name = "id")
public class UsuarioCliente extends Usuario {

    @Column(nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false)
    private Integer puntosAcumulados = 0;

    public UsuarioCliente() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Integer getPuntosAcumulados() {
        return puntosAcumulados;
    }

    public void setPuntosAcumulados(Integer puntosAcumulados) {
        this.puntosAcumulados = puntosAcumulados;
    }
}
