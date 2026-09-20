package com.tallerwebi.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "customer")
public class Customer extends User {

    @Column(name = "username", unique = true)
    private String username;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "accumulated_points")
    private Integer accumulatedPoints;
}
