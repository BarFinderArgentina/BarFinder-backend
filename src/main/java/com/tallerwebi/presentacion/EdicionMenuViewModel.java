package com.tallerwebi.presentacion;

import java.util.ArrayList;
import java.util.List;

public class EdicionMenuViewModel {
    private Long sucursalId;
    private String nombreSucursal;
    // Esta lista es la que Thymeleaf va a llenar automáticamente
    private List<ItemMenuViewModel> items = new ArrayList<>();

    public EdicionMenuViewModel() {}

    // Getters y Setters
    public Long getSucursalId() { return sucursalId; }
    public void setSucursalId(Long sucursalId) { this.sucursalId = sucursalId; }
    public String getNombreSucursal() { return nombreSucursal; }
    public void setNombreSucursal(String nombreSucursal) { this.nombreSucursal = nombreSucursal; }
    public List<ItemMenuViewModel> getItems() { return items; }
    public void setItems(List<ItemMenuViewModel> items) { this.items = items; }
}