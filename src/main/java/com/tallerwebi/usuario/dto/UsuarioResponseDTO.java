package com.tallerwebi.usuario.dto;

import com.tallerwebi.usuario.RolUsuario;
import java.util.UUID;

/**
 * DTO de salida con los datos públicos del perfil del usuario.
 */
public class UsuarioResponseDTO {

    private UUID id;
    private String nombre;
    private String username;
    private String email;
    private String telefono;
    private String fechaNacimiento;
    private String fotoPerfilUrl;
    private String urlFotoPerfil;
    private RolUsuario rol;
    private UUID localId; // Solo aplica si es Dueño

    // Campos específicos para Dueño / Encargado
    private String cuit;
    private String razonSocial;
    private String condicionFiscal;
    private String cbu;
    private String cuil;

    public UsuarioResponseDTO() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getFotoPerfilUrl() { return fotoPerfilUrl; }
    public void setFotoPerfilUrl(String fotoPerfilUrl) { this.fotoPerfilUrl = fotoPerfilUrl; }

    public String getUrlFotoPerfil() { return urlFotoPerfil; }
    public void setUrlFotoPerfil(String urlFotoPerfil) { this.urlFotoPerfil = urlFotoPerfil; }

    public RolUsuario getRol() { return rol; }
    public void setRol(RolUsuario rol) { this.rol = rol; }

    public UUID getLocalId() { return localId; }
    public void setLocalId(UUID localId) { this.localId = localId; }

    public String getCuit() { return cuit; }
    public void setCuit(String cuit) { this.cuit = cuit; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getCondicionFiscal() { return condicionFiscal; }
    public void setCondicionFiscal(String condicionFiscal) { this.condicionFiscal = condicionFiscal; }

    public String getCbu() { return cbu; }
    public void setCbu(String cbu) { this.cbu = cbu; }

    public String getCuil() { return cuil; }
    public void setCuil(String cuil) { this.cuil = cuil; }
}
