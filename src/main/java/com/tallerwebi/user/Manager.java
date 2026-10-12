package com.tallerwebi.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "manager")
public class Manager extends User {

    @Column(name = "cuil", unique = true)
    private String cuil;

    @Column(name = "contact_phone")
    private String contactPhone;
}
