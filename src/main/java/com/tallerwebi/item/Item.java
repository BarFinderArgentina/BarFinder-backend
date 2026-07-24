package com.tallerwebi.item;

import com.tallerwebi.local.Local;
import com.tallerwebi.shared.AuditableEntity;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Item — representa un producto del catálogo maestro de un Local.
 * Puede aparecer en el menú de múltiples Sucursales (a través de ItemMenuSucursal).
 */
@Entity
@Table(name = "item")
@SQLDelete(sql = "UPDATE item SET activo = false WHERE id=?")
@Where(clause = "activo = true")
public class Item extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NombreGeneral nombreGeneral;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClasificacionItem clasificacionItem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoItem tipoItem;

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemMenuSucursal> variantes = new ArrayList<>();

    public Item() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Local getLocal() { return local; }
    public void setLocal(Local local) { this.local = local; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public NombreGeneral getNombreGeneral() { return nombreGeneral; }
    public void setNombreGeneral(NombreGeneral nombreGeneral) { this.nombreGeneral = nombreGeneral; }

    public ClasificacionItem getClasificacionItem() { return clasificacionItem; }
    public void setClasificacionItem(ClasificacionItem clasificacionItem) { this.clasificacionItem = clasificacionItem; }

    public TipoItem getTipoItem() { return tipoItem; }
    public void setTipoItem(TipoItem tipoItem) { this.tipoItem = tipoItem; }

    public List<ItemMenuSucursal> getVariantes() { return variantes; }
    public void setVariantes(List<ItemMenuSucursal> variantes) { this.variantes = variantes; }
}
