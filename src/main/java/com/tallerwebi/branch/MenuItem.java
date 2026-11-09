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
@Table(
        name = "menu_item",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_menu_item_section_product", columnNames = {"menu_section_id", "product_id"})
        }
)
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

    @Column(name = "ratings_count", nullable = false)
    @Builder.Default
    private Long ratingsCount = 0L;

    // Relación anterior directa con Branch (Deprecada y removida en favor de MenuSection):
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "branch_id")
    // @ToString.Exclude
    // @EqualsAndHashCode.Exclude
    // private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "menu_section_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private MenuSection menuSection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Product product;

    @Transient
    private Branch transientBranch;

    /**
     * Helper de navegación que resuelve la sucursal propietaria a través de la jerarquía
     * MenuItem -> MenuSection -> Menu -> Branch.
     */
    public Branch getBranch() {
        if (menuSection != null && menuSection.getMenu() != null) {
            return menuSection.getMenu().getBranch();
        }
        return transientBranch;
    }

    public void setBranch(Branch branch) {
        this.transientBranch = branch;
        if (this.menuSection == null && branch != null) {
            Menu m = Menu.builder().branch(branch).name("Default Menu").build();
            this.menuSection = MenuSection.builder().menu(m).name("Default Section").build();
        } else if (this.menuSection != null && this.menuSection.getMenu() != null) {
            this.menuSection.getMenu().setBranch(branch);
        }
    }

    public static class MenuItemBuilder {
        public MenuItemBuilder branch(Branch branch) {
            if (branch != null) {
                Menu m = Menu.builder().branch(branch).name("Default Menu").build();
                MenuSection s = MenuSection.builder().menu(m).name("Default Section").build();
                this.menuSection(s);
            }
            return this;
        }
    }
}
