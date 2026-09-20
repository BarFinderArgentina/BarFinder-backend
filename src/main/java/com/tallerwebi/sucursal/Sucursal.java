package com.tallerwebi.sucursal;

import com.tallerwebi.local.Local;
import com.tallerwebi.usuario.Encargado;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "sucursal")
public class Sucursal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "capacidad")
    private Long capacidad;

    @Column(name = "acepta_reservas")
    private Boolean aceptaReservas;

    @Column(name = "tolerancia_reserva_minutos")
    private Integer toleranciaReservaMinutos;

    @Column(name = "qr_token", unique = true)
    private String qrToken;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "sucursal_vibe_tag", joinColumns = @JoinColumn(name = "id_sucursal"))
    @Column(name = "vibe_tag")
    @Builder.Default
    private List<String> vibeTags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_local", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Local local;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_encargado")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Encargado encargado;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_direccion")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private DireccionSucursal direccion;
}
