package com.tallerwebi.usuario;

import com.tallerwebi.local.Local;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

/**
 * Subentidad que representa al Dueño de un Local.
 * Tiene acceso a su Local matriz (y a través de él, a todas sus Sucursales).
 */
@Entity
public class UsuarioDueno extends Usuario {

    @OneToOne
    private Local local;

    public UsuarioDueno() {
    }

    public UsuarioDueno(Local local) {
        super();
        this.local = local;
    }

    public Local getLocal() { return local; }
    public void setLocal(Local local) { this.local = local; }
}
