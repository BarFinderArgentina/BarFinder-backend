package com.tallerwebi.dominio;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuario")
// Cuando se llame a un delete, hace un update
@SQLDelete(sql = "UPDATE usuario SET activo = false WHERE id=?")
// Cuando se haga un select, filtra los inactivos
@Where(clause = "activo = true")
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuario extends AuditableEntity {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(name="cognito_id", nullable=false, unique=true)
    private String cognitoId;

    @Column(nullable = false)
    private String nombre;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    private RolUsuario rol;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DireccionUsuario> direcciones = new ArrayList<>();

    @OneToMany(mappedBy = "usuario", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Reserva> reservas = new ArrayList<>();

    @OneToMany(mappedBy = "usuario", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Visita> visitas = new ArrayList<>();

    public Usuario() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCognitoId() {
        return cognitoId;
    }

    public void setCognitoId(String cognitoId) {
        this.cognitoId = cognitoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }

    public List<DireccionUsuario> getDirecciones() {
        return direcciones;
    }

    public void setDirecciones(List<DireccionUsuario> direcciones) {
        this.direcciones = direcciones;
    }

    public void agregarDireccion(DireccionUsuario direccion) {
        direcciones.add(direccion);
        direccion.setUsuario(this);
    }

    public void eliminarDireccion(DireccionUsuario direccion) {
        direcciones.remove(direccion);
        direccion.setUsuario(null);
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    public void setReservas(List<Reserva> reservas) {
        this.reservas = reservas;
    }

    public void agregarReserva(Reserva reserva) {
        reservas.add(reserva);
        reserva.setUsuario(this);
    }

    public void eliminarReserva(Reserva reserva) {
        reservas.remove(reserva);
        reserva.setUsuario(null);
    }

    public List<Visita> getVisitas() {
        return visitas;
    }

    public void setVisitas(List<Visita> visitas) {
        this.visitas = visitas;
    }

    public void agregarVisita(Visita visita) {
        visitas.add(visita);
        visita.setUsuario(this);
    }

    public void eliminarVisita(Visita visita) {
        visitas.remove(visita);
        visita.setUsuario(null);
    }
}
