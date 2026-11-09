package com.tallerwebi.branch.dto;

import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItemDTO {
    private UUID id;
    private UUID sectionId;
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
}
