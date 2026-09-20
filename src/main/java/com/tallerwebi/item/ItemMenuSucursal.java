package com.tallerwebi.item;

import com.tallerwebi.sucursal.Sucursal;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "item_menu_sucursal")
public class ItemMenuSucursal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "precio")
    private Double precio;

    @Column(name = "disponibilidad")
    private Boolean disponibilidad;

    @Column(name = "activo")
    private Boolean activo;

    @Column(name = "agotado", nullable = false)
    @Builder.Default
    private Boolean agotado = false;

    @Column(name = "promedio")
    private Double promedio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sucursal")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Sucursal sucursal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_item")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Item item;

    public Boolean isActivo() {
        return activo != null && activo;
    }

    public Boolean isAgotado() {
        return agotado != null && agotado;
    }
}
