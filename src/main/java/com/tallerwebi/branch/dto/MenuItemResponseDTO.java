package com.tallerwebi.branch.dto;

import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductType;

import java.util.UUID;

public class MenuItemResponseDTO {
    private UUID id;
    private UUID productId;
    private String name;
    private String description;
    private String imageUrl;
    private ProductCategory category;
    private ProductType type;
    private Double price;
    private Boolean available;
    private Boolean active;
    private Boolean outOfStock;
    private Double averageRating;
    private Long ratingsCount;

    public MenuItemResponseDTO() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public UUID getItemId() { return productId; }
    public void setItemId(UUID productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNombre() { return name; }
    public void setNombre(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public ProductCategory getCategory() { return category; }
    public void setCategory(ProductCategory category) { this.category = category; }
    public ProductCategory getClasificacionItem() { return category; }
    public void setClasificacionItem(ProductCategory category) { this.category = category; }

    public ProductType getType() { return type; }
    public void setType(ProductType type) { this.type = type; }
    public ProductType getTipoItem() { return type; }
    public void setTipoItem(ProductType type) { this.type = type; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public Double getPrecio() { return price; }
    public void setPrecio(Double price) { this.price = price; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
    public Boolean getDisponibilidad() { return available; }
    public void setDisponibilidad(Boolean available) { this.available = available; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public Boolean getActivo() { return active; }
    public void setActivo(Boolean active) { this.active = active; }

    public Boolean getOutOfStock() { return outOfStock; }
    public void setOutOfStock(Boolean outOfStock) { this.outOfStock = outOfStock; }
    public Boolean getAgotado() { return outOfStock; }
    public void setAgotado(Boolean outOfStock) { this.outOfStock = outOfStock; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }

    public Long getRatingsCount() { return ratingsCount; }
    public void setRatingsCount(Long ratingsCount) { this.ratingsCount = ratingsCount; }
}
