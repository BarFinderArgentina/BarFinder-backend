package com.tallerwebi.branch.dto;

import java.util.UUID;

public class MenuEditRequestDTO {
    private UUID productId;
    private Double price;
    private Boolean available;

    public MenuEditRequestDTO() {}

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public UUID getItemId() { return productId; }
    public void setItemId(UUID productId) { this.productId = productId; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public Double getPrecio() { return price; }
    public void setPrecio(Double price) { this.price = price; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
    public Boolean getDisponibilidad() { return available; }
    public void setDisponibilidad(Boolean available) { this.available = available; }
}
