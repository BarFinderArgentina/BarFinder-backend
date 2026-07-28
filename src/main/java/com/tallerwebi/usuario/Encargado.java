package com.tallerwebi.usuario;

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
@Table(name = "encargado")
public class Encargado extends Usuario {

    @Column(name = "cuil", unique = true)
    private String cuil;

    @Column(name = "telefono_contacto")
    private String telefonoContacto;
}
