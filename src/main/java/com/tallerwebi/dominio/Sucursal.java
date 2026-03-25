package com.tallerwebi.dominio;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sucursal")
// Cuando se llame a un delete, hace un update
@SQLDelete(sql = "UPDATE sucursal SET activo = false WHERE id=?")
// Cuando se haga un select, filtra los inactivos
@Where(clause = "activo = true")
public class Sucursal extends AuditableEntity {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "local_id")
    private Local local;

    @OneToOne
    private UsuarioEncargado encargado;

    @Column(nullable = false)
    private String nombre;

    private Long capacidad;

    @Column(name = "acepta_reservas", nullable = false)
    private boolean aceptaReservas;

    @OneToOne
    private DireccionSucursal direccion;

    @OneToMany(mappedBy = "sucursal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Horario> horarios = new ArrayList<>();

    @OneToMany(mappedBy = "sucursal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemMenuSucursal> menu = new ArrayList<>();

    @OneToMany(mappedBy = "sucursal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reserva> reservas = new ArrayList<>();

    @OneToMany(mappedBy = "sucursal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Visita> visitas = new ArrayList<>();

    public Sucursal() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Local getLocal() {
        return local;
    }

    public void setLocal(Local local) {
        this.local = local;
    }

    public UsuarioEncargado getEncargado() {
        return encargado;
    }

    public void setEncargado(UsuarioEncargado encargado) {
        this.encargado = encargado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Long capacidad) {
        this.capacidad = capacidad;
    }

    public boolean getAceptaReservas() {
        return aceptaReservas;
    }

    public void setAceptaReservas(boolean aceptaReservas) {
        this.aceptaReservas = aceptaReservas;
    }

    public DireccionSucursal getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionSucursal direccion) {
        this.direccion = direccion;
    }

    public List<Horario> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<Horario> horarios) {
        this.horarios = horarios;
    }

    public void agregarHorario(Horario horario) {
        horarios.add(horario);
        horario.setSucursal(this);
    }

    public void eliminarHorario(Horario horario) {
        horarios.remove(horario);
        horario.setSucursal(null);
    }

    public List<ItemMenuSucursal> getMenu() {
        return menu;
    }

    public void setMenu(List<ItemMenuSucursal> menu) {
        this.menu = menu;
    }

    public void agregarItemMenu(ItemMenuSucursal item) {
        menu.add(item);
        item.setSucursal(this);
    }

    public void eliminarItemMenu(ItemMenuSucursal item) {
        menu.remove(item);
        item.setSucursal(null);
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    public void setReservas(List<Reserva> reservas) {
        this.reservas = reservas;
    }

    public void agregarReserva(Reserva reserva) {
        reservas.add(reserva);
        reserva.setSucursal(this);
    }

    public void eliminarReserva(Reserva reserva) {
        reservas.remove(reserva);
        reserva.setSucursal(null);
    }

    public List<Visita> getVisitas() {
        return visitas;
    }

    public void setVisitas(List<Visita> visitas) {
        this.visitas = visitas;
    }

    public void agregarVisita(Visita visita) {
        visitas.add(visita);
        visita.setSucursal(this);
    }

    public void eliminarVisita(Visita visita) {
        visitas.remove(visita);
        visita.setSucursal(null);
    }
}
