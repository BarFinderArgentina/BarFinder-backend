package com.tallerwebi.brand.dto;

public class BrandRequestDTO {
    private String name;

    public BrandRequestDTO() {}

    public BrandRequestDTO(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNombre() { return name; }
    public void setNombre(String name) { this.name = name; }
}
