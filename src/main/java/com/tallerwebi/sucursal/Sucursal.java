package com.tallerwebi.sucursal;

import com.tallerwebi.item.ItemMenuSucursal;
import com.tallerwebi.local.Local;
import com.tallerwebi.shared.AuditableEntity;
import com.tallerwebi.usuario.UsuarioEncargado;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad de dominio Sucursal — punto físico de operación de un Local.
 * Una Sucursal pertenece a un Local y puede tener un Encargado asignado,
 * un menú de ítems con precios propios, horarios y reservas.
 */
@Entity
@Table(name = "sucursal")
@SQLDelete(sql = "UPDATE sucursal SET activo = false WHERE id=?")
@Where(clause = "activo = true")
public class Sucursal extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @OneToOne
    @JoinColumn(nullable = false)
    private UsuarioEncargado encargado;

    @Column(nullable = false)
    private String nombre;

    private Long capacidad;

    @Column(name = "acepta_reservas", nullable = false)
    private boolean aceptaReservas;

    @OneToOne(cascade = CascadeType.ALL)
    private DireccionSucursal direccion;

    @OneToMany(mappedBy = "sucursal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemMenuSucursal> menu = new ArrayList<>();

    public Sucursal() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Local getLocal() { return local; }
    public void setLocal(Local local) { this.local = local; }

    public UsuarioEncargado getEncargado() { return encargado; }
    public void setEncargado(UsuarioEncargado encargado) { this.encargado = encargado; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Long getCapacidad() { return capacidad; }
    public void setCapacidad(Long capacidad) { this.capacidad = capacidad; }

    public boolean getAceptaReservas() { return aceptaReservas; }
    public void setAceptaReservas(boolean aceptaReservas) { this.aceptaReservas = aceptaReservas; }

    public DireccionSucursal getDireccion() { return direccion; }
    public void setDireccion(DireccionSucursal direccion) { this.direccion = direccion; }

    public List<ItemMenuSucursal> getMenu() { return menu; }
    public void setMenu(List<ItemMenuSucursal> menu) { this.menu = menu; }

    // ── Métodos de conveniencia ──────────────────────────────

    public void agregarItemMenu(ItemMenuSucursal item) {
        menu.add(item);
        item.setSucursal(this);
    }

    public void eliminarItemMenu(ItemMenuSucursal item) {
        menu.remove(item);
        item.setSucursal(null);
    }
}
