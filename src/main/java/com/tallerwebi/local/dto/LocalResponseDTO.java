package com.tallerwebi.local.dto;

import java.util.UUID;

public class LocalResponseDTO {

    private UUID id;
    private String nombre;
    private String duenoEmail;

    public LocalResponseDTO() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDuenoEmail() { return duenoEmail; }
    public void setDuenoEmail(String duenoEmail) { this.duenoEmail = duenoEmail; }
}
