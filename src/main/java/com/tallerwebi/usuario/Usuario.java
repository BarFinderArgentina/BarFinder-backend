package com.tallerwebi.usuario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "cognito_id", unique = true, nullable = false)
    private String cognitoId;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "nombre_completo")
    private String nombreCompleto;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "foto_perfil_url")
    private String fotoPerfilUrl;

    @Column(name = "fecha_registro")
    private LocalDate fechaRegistro;

    @Column(name = "activo")
    private Boolean activo;

    public RolUsuario getRol() {
        if (this instanceof Dueno) {
            return RolUsuario.DUENO;
        }
        if (this instanceof Encargado) {
            return RolUsuario.ENCARGADO;
        }
        if (this instanceof Cliente) {
            return RolUsuario.CLIENTE;
        }
        return null;
    }

    public String getNombre() {
        return nombreCompleto;
    }
}
