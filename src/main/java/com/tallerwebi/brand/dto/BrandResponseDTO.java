package com.tallerwebi.brand.dto;

import java.util.UUID;

public class BrandResponseDTO {
    private UUID id;
    private String name;
    private String ownerEmail;

    public BrandResponseDTO() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNombre() { return name; }
    public void setNombre(String name) { this.name = name; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public String getDuenoEmail() { return ownerEmail; }
    public void setDuenoEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }
}
