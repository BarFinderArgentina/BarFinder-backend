package com.tallerwebi.item;

import com.tallerwebi.local.Local;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "url_imagen")
    private String urlImagen;

    @Enumerated(EnumType.STRING)
    @Column(name = "clasificacion")
    private ClasificacionItem clasificacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo")
    private TipoItem tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_local")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Local local;

    public TipoItem getTipoItem() {
        return tipo;
    }

    public ClasificacionItem getClasificacionItem() {
        return clasificacion;
    }

    public String getNombreGeneral() {
        return nombre;
    }
}
