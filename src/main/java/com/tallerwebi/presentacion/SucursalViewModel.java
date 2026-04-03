package com.tallerwebi.presentacion;

public class SucursalViewModel {

    // Datos propios de la sucursal
    private Long id;
    private String nombre;
    private Long capacidad;
    private boolean aceptaReservas;

    // Dato del encargado (Lo pedimos por mail en la vista)
    private String emailEncargado;
    private String nombreEncargado;

    // Datos de la ubicación (Aplanados desde los inputs del mapa)
    private String direccionTexto;
    private String localidad;
    private Double latitud;
    private Double longitud;

    public SucursalViewModel() {
    }

    // --- GETTERS Y SETTERS ---

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Long getCapacidad() { return capacidad; }
    public void setCapacidad(Long capacidad) { this.capacidad = capacidad; }

    public boolean isAceptaReservas() { return aceptaReservas; }
    public void setAceptaReservas(boolean aceptaReservas) { this.aceptaReservas = aceptaReservas; }

    public String getEmailEncargado() { return emailEncargado; }
    public void setEmailEncargado(String emailEncargado) { this.emailEncargado = emailEncargado; }

    public String getDireccionTexto() { return direccionTexto; }
    public void setDireccionTexto(String direccionTexto) { this.direccionTexto = direccionTexto; }

    public String getLocalidad() { return localidad; }
    public void setLocalidad(String localidad) { this.localidad = localidad; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreEncargado() {
        return nombreEncargado;
    }

    public void setNombreEncargado(String nombreEncargado) {
        this.nombreEncargado = nombreEncargado;
    }
}