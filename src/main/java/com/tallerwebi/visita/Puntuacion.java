package com.tallerwebi.visita;

import com.tallerwebi.item.ItemMenuSucursal;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "puntuacion")
public class Puntuacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "puntaje")
    private Integer puntaje;

    @Column(name = "comentario")
    private String comentario;

    @Column(name = "foto_url")
    private String fotoUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_visita")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Visita visita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_item_menu_sucursal")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ItemMenuSucursal itemMenuSucursal;
}
