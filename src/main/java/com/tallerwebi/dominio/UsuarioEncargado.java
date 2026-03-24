package com.tallerwebi.dominio;

import javax.persistence.Entity;
import javax.persistence.OneToOne;

@Entity
public class UsuarioEncargado extends Usuario{

    @OneToOne(mappedBy = "encargado")
    private Sucursal sucursal;

    public UsuarioEncargado() {
    }

    public UsuarioEncargado(Sucursal sucursal) {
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
