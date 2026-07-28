package com.tallerwebi.shared;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * Clase base para direcciones físicas.
 * Usa JOINED inheritance para que DireccionSucursal y DireccionUsuario
 * tengan sus propias tablas con FK a esta.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "direccion")
@Inheritance(strategy = InheritanceType.JOINED)
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "direccion_texto", nullable = false)
    private String direccionTexto;

    @Column(nullable = false)
    private String localidad;

    @Column(nullable = false)
    private double latitud;

    @Column(nullable = false)
    private double longitud;
}
