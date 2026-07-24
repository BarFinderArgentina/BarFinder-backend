package com.tallerwebi.local.dto;

public class LocalResponseDTO {

    private Long id;
    private String nombre;
    private String duenoEmail;

    public LocalResponseDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDuenoEmail() { return duenoEmail; }
    public void setDuenoEmail(String duenoEmail) { this.duenoEmail = duenoEmail; }
}
