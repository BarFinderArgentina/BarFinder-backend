package com.tallerwebi.fidelizacion;

import com.tallerwebi.item.ItemMenuSucursal;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "promocion_item")
public class PromocionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_promocion")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Promocion promocion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_item_menu_sucursal")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ItemMenuSucursal itemMenuSucursal;
}
