package com.tallerwebi.presentacion;

import com.tallerwebi.dominio.ClasificacionItem;
import com.tallerwebi.dominio.NombreGeneral;
import com.tallerwebi.dominio.TipoItem;

public class ItemViewModel {

    private Long id;
    private String nombre;
    private String descripcion;
    private NombreGeneral nombreGeneral;
    private ClasificacionItem clasificacionItem;
    private TipoItem tipoItem;

    public ItemViewModel() {
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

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
}