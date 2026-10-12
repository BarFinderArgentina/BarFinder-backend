package com.tallerwebi.shared;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * Base entity for physical addresses using JOINED inheritance.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "address")
@Inheritance(strategy = InheritanceType.JOINED)
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "address_text", nullable = false)
    private String addressText;

    @Column(nullable = false)
    private String locality;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;
}
