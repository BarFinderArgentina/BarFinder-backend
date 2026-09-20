package com.tallerwebi.item.dto;

import com.tallerwebi.item.ClasificacionItem;
import com.tallerwebi.item.NombreGeneral;
import com.tallerwebi.item.TipoItem;

import java.util.UUID;

public class ItemResponseDTO {

    private UUID id;
    private String nombre;
    private String descripcion;
    private String urlImagen;
    private NombreGeneral nombreGeneral;
    private ClasificacionItem clasificacionItem;
    private TipoItem tipoItem;

    public ItemResponseDTO() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getUrlImagen() { return urlImagen; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }

    public NombreGeneral getNombreGeneral() { return nombreGeneral; }
    public void setNombreGeneral(NombreGeneral nombreGeneral) { this.nombreGeneral = nombreGeneral; }

    public ClasificacionItem getClasificacionItem() { return clasificacionItem; }
    public void setClasificacionItem(ClasificacionItem clasificacionItem) { this.clasificacionItem = clasificacionItem; }

    public TipoItem getTipoItem() { return tipoItem; }
    public void setTipoItem(TipoItem tipoItem) { this.tipoItem = tipoItem; }
}
