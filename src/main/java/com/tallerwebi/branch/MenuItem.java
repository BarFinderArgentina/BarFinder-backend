package com.tallerwebi.branch;

import com.tallerwebi.product.Product;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "menu_item")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "price")
    private Double price;

    @Column(name = "is_available")
    private Boolean available;

    @Column(name = "is_active")
    private Boolean active;

    @Column(name = "is_out_of_stock", nullable = false)
    @Builder.Default
    private Boolean outOfStock = false;

    @Column(name = "average_rating")
    private Double averageRating;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Product product;

    public Boolean isActivo() {
        return active != null && active;
    }

    public Boolean isAgotado() {
        return outOfStock != null && outOfStock;
    }

    // Compatibility getters & setters
    public Double getPrecio() { return price; }
    public void setPrecio(Double price) { this.price = price; }

    public Boolean getDisponibilidad() { return available; }
    public void setDisponibilidad(Boolean available) { this.available = available; }

    public Boolean getActivo() { return active; }
    public void setActivo(Boolean active) { this.active = active; }

    public Boolean getAgotado() { return outOfStock; }
    public void setAgotado(Boolean outOfStock) { this.outOfStock = outOfStock; }

    public Branch getSucursal() { return branch; }
    public void setSucursal(Branch branch) { this.branch = branch; }

    public Product getItem() { return product; }
    public void setItem(Product product) { this.product = product; }
}
