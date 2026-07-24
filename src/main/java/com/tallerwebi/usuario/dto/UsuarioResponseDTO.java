package com.tallerwebi.usuario.dto;

import com.tallerwebi.usuario.RolUsuario;

/**
 * DTO de salida con los datos públicos del perfil del usuario.
 */
public class UsuarioResponseDTO {

    private Long id;
    private String nombre;
    private String username;
    private String email;
    private RolUsuario rol;
    private Long localId; // Solo aplica si es Dueño

    public UsuarioResponseDTO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public RolUsuario getRol() { return rol; }
    public void setRol(RolUsuario rol) { this.rol = rol; }

    public Long getLocalId() { return localId; }
    public void setLocalId(Long localId) { this.localId = localId; }
}
