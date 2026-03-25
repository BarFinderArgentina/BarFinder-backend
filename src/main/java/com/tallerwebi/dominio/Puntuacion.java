package com.tallerwebi.dominio;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "puntuacion")
// Cuando se llame a un delete, hace un update
@SQLDelete(sql = "UPDATE puntuacion SET activo = false WHERE id=?")
// Cuando se haga un select, filtra los inactivos
@Where(clause = "activo = true")
public class Puntuacion extends AuditableEntity {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "visita_id")
    private Visita visita;

    @ManyToOne
    @JoinColumn(name = "itemMenuSucursal_id")
    private ItemMenuSucursal itemMenuSucursal;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private int puntaje;

    @Column(nullable = true)
    private String comentario;

    public Puntuacion() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Visita getVisita() {
        return visita;
    }

    public void setVisita(Visita visita) {
        this.visita = visita;
    }

    public ItemMenuSucursal getItemMenuSucursal() {
        return itemMenuSucursal;
    }

    public void setItemMenuSucursal(ItemMenuSucursal itemMenuSucursal) {
        this.itemMenuSucursal = itemMenuSucursal;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
}
