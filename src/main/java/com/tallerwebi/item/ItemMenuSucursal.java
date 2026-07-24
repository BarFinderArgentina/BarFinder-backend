package com.tallerwebi.item;

import com.tallerwebi.sucursal.Sucursal;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla de unión entre Item (catálogo maestro) y Sucursal.
 * Almacena el precio y estado de activación de cada ítem en cada sucursal,
 * y las puntuaciones recibidas por ese ítem en esa sucursal.
 */
@Entity
public class ItemMenuSucursal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sucursal_id")
    private Sucursal sucursal;

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(nullable = false)
    private double precio;

    @Column(nullable = false)
    private boolean activo;

    @Column(nullable = false)
    private double promedio;

    public ItemMenuSucursal() {
    }

    // ──────────────────────────────────────────────────────────
    // Getters & Setters
    // ──────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Sucursal getSucursal() { return sucursal; }
    public void setSucursal(Sucursal sucursal) { this.sucursal = sucursal; }

    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public double getPromedio() { return promedio; }
    public void setPromedio(double promedio) { this.promedio = promedio; }
}
