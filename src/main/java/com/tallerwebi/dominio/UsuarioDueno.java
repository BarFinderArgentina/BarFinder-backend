package com.tallerwebi.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

@Entity
public class UsuarioDueno extends Usuario{

    @OneToOne
    private Local local;

    public UsuarioDueno() {
    }

    public UsuarioDueno(Local local) {
        super();
        this.local = local;
    }

    public Local getLocal() {
        return local;
    }

    public void setLocal(Local local) {
        this.local = local;
    }
}
