package com.tallerwebi.local;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "suscripcion_local")
public class SuscripcionLocal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoSuscripcion estado;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_local")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Local local;
}
