package com.tallerwebi.branch;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Representa una carta o menú ofertado por un establecimiento gastronómico (Branch).
 * Soporta doble bandera de disponibilidad: manual (isActive) y rango horario (startTime - endTime).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "menu")
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "deleted", nullable = false, columnDefinition = "boolean default false")
    @Builder.Default
    private Boolean deleted = false;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Branch branch;

    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<MenuSection> sections = new ArrayList<>();

    /**
     * Evalúa si el menú está disponible actualmente según la doble bandera.
     */
    public boolean isCurrentlyAvailable() {
        return isAvailableAt(LocalTime.now());
    }

    /**
     * Evalúa la disponibilidad en un horario específico.
     * Contempla tanto franjas diurnas como franjas nocturnas que cruzan la medianoche.
     */
    public boolean isAvailableAt(LocalTime time) {
        if (Boolean.TRUE.equals(deleted)) {
            return false;
        }
        if (Boolean.FALSE.equals(isActive)) {
            return false;
        }
        if (startTime == null || endTime == null) {
            return true;
        }
        if (startTime.isBefore(endTime)) {
            return !time.isBefore(startTime) && !time.isAfter(endTime);
        } else {
            return !time.isBefore(startTime) || !time.isAfter(endTime);
        }
    }
}
