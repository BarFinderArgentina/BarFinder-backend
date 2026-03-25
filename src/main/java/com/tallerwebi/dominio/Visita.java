package com.tallerwebi.dominio;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "visita")
// Cuando se llame a un delete, hace un update
@SQLDelete(sql = "UPDATE visita SET activo = false WHERE id=?")
// Cuando se haga un select, filtra los inactivos
@Where(clause = "activo = true")
public class Visita extends AuditableEntity {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "sucursal_id")
    private Sucursal sucursal;

    @Column(name= "fecha", nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    private OrigenVisita origen;

    @OneToMany(mappedBy = "visita", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Puntuacion> puntuaciones = new ArrayList<>();

    public Visita() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public void setSucursal(Sucursal sucursal) {
        this.sucursal = sucursal;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public OrigenVisita getOrigen() {
        return origen;
    }

    public void setOrigen(OrigenVisita origen) {
        this.origen = origen;
    }

    public List<Puntuacion> getPuntuaciones() {
        return puntuaciones;
    }

    public void setPuntuaciones(List<Puntuacion> puntuaciones) {
        this.puntuaciones = puntuaciones;
    }

    public void agregarPuntuacion(Puntuacion puntuacion) {
        puntuaciones.add(puntuacion);
        puntuacion.setVisita(this);
    }
}
