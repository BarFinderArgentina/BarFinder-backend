package com.tallerwebi.sucursal;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Entidad de dirección específica de una Sucursal.
 * Extiende {@code Direccion} (en shared/) agregando la referencia inversa.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "direccion_sucursal")
public class DireccionSucursal extends com.tallerwebi.shared.Direccion {

    @OneToOne(mappedBy = "direccion")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Sucursal sucursal;
}
