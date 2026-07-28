package com.tallerwebi.shared;

import com.tallerwebi.sucursal.Sucursal;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Time;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "horario")
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sucursal")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Sucursal sucursal;

    @Enumerated(EnumType.STRING)
    private DiaSemana dia;

    @Column(name = "hora_apertura", nullable = false)
    private Time horaApertura;

    @Column(name = "hora_cierre", nullable = false)
    private Time horaCierre;
}
