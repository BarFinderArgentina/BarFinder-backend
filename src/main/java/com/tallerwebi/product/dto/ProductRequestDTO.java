package com.tallerwebi.product.dto;

import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProductRequestDTO {

    @NotBlank(message = "El nombre del producto es obligatorio")
    private String name;

    private String description;
    private String imageUrl;

    @NotNull(message = "La categoría del producto es obligatoria")
    private ProductCategory category;

    @NotNull(message = "El tipo de producto es obligatorio")
    private ProductType type;

    public ProductRequestDTO() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNombre() { return name; }
    public void setNombre(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDescripcion() { return description; }
    public void setDescripcion(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getUrlImagen() { return imageUrl; }
    public void setUrlImagen(String imageUrl) { this.imageUrl = imageUrl; }

    public ProductCategory getCategory() { return category; }
    public void setCategory(ProductCategory category) { this.category = category; }
    public ProductCategory getClasificacionItem() { return category; }
    public void setClasificacionItem(ProductCategory category) { this.category = category; }

    public ProductType getType() { return type; }
    public void setType(ProductType type) { this.type = type; }
    public ProductType getTipoItem() { return type; }
    public void setTipoItem(ProductType type) { this.type = type; }
}
