package com.tallerwebi.local;

import com.tallerwebi.item.Item;
import com.tallerwebi.shared.AuditableEntity;
import com.tallerwebi.sucursal.Sucursal;
import com.tallerwebi.usuario.UsuarioDueno;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Local — el "local matriz" que agrupa sucursales e ítems del catálogo.
 * Un Local pertenece a un UsuarioDueno.
 */
@Entity
@Table(name = "local")
@SQLDelete(sql = "UPDATE local SET activo = false WHERE id=?")
@Where(clause = "activo = true")
public class Local extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @OneToOne
    @JoinColumn(nullable = false)
    private UsuarioDueno duenio;

    @OneToMany(mappedBy = "local", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Item> items = new ArrayList<>();

    @OneToMany(mappedBy = "local", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sucursal> sucursales = new ArrayList<>();

    public Local() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public UsuarioDueno getDuenio() { return duenio; }
    public void setDuenio(UsuarioDueno duenio) { this.duenio = duenio; }

    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }

    public List<Sucursal> getSucursales() { return sucursales; }
    public void setSucursales(List<Sucursal> sucursales) { this.sucursales = sucursales; }
}
