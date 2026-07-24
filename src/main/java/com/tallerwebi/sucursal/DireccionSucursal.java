package com.tallerwebi.sucursal;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

/**
 * Entidad de dirección específica de una Sucursal.
 * Extiende {@code Direccion} (en shared/) agregando la referencia inversa.
 */
@Entity
public class DireccionSucursal extends com.tallerwebi.shared.Direccion {

    @OneToOne(mappedBy = "direccion")
    private Sucursal sucursal;

    public DireccionSucursal() {
    }

    public DireccionSucursal(Sucursal sucursal) {
        super();
        this.sucursal = sucursal;
    }

    public Sucursal getSucursal() { return sucursal; }
    public void setSucursal(Sucursal sucursal) { this.sucursal = sucursal; }
}
