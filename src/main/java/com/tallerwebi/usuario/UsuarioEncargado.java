package com.tallerwebi.usuario;

import com.tallerwebi.sucursal.Sucursal;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

/**
 * Subentidad que representa al Encargado (Staff) de una Sucursal.
 */
@Entity
public class UsuarioEncargado extends Usuario {

    @OneToOne(mappedBy = "encargado")
    private Sucursal sucursal;

    public UsuarioEncargado() {
    }

    public UsuarioEncargado(Sucursal sucursal) {
        super();
        this.sucursal = sucursal;
    }

    public Sucursal getSucursal() { return sucursal; }
    public void setSucursal(Sucursal sucursal) { this.sucursal = sucursal; }
}
