package com.tallerwebi.fidelizacion;

import com.tallerwebi.usuario.Cliente;
import com.tallerwebi.visita.Visita;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "movimiento_puntos")
public class MovimientoPuntos {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "cantidad")
    private Integer cantidad;

    @Column(name = "fecha_movimiento")
    private LocalDateTime fechaMovimiento;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "saldo_resultante")
    private Integer saldoResultante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_visita", nullable = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Visita visita;
}
