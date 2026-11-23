package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "normalized_name", nullable = false)
    private String normalizedName;

    @PrePersist
    @PreUpdate
    public void prePersistOrUpdate() {
        if (this.normalizedName == null || this.normalizedName.isBlank()) {
            this.normalizedName = com.tallerwebi.search.SearchNormalizer.normalize(this.name);
        }
    }

    @Column(name = "description")
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private ProductCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private ProductType type;

    /**
     * Logical deletion flag. A deleted product is hidden from the catalog, menus and search,
     * while historical reviews of its menu items are preserved.
     */
    @Column(name = "deleted", nullable = false, columnDefinition = "boolean default false")
    @Builder.Default
    private Boolean deleted = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Brand brand;

    // Backward compatibility helpers
    public String getNombre() { return name; }
    public void setNombre(String name) { this.name = name; }

    public String getDescripcion() { return description; }
    public void setDescripcion(String description) { this.description = description; }

    public String getUrlImagen() { return imageUrl; }
    public void setUrlImagen(String imageUrl) { this.imageUrl = imageUrl; }

    public Brand getLocal() { return brand; }
    public void setLocal(Brand brand) { this.brand = brand; }
}
