package com.tallerwebi.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

@Entity
public class DireccionSucursal extends Direccion {

    @OneToOne(mappedBy = "direccion")
    private Sucursal sucursal;

    public DireccionSucursal() {
    }

    public DireccionSucursal(Sucursal sucursal) {
        super();
        this.sucursal = sucursal;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public void setSucursal(Sucursal sucursal) {
        this.sucursal = sucursal;
    }
}
