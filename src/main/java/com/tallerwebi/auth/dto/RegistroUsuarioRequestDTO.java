package com.tallerwebi.auth.dto;

/**
 * DTO de entrada para registrar un usuario (Cliente, Dueño de Bar o Encargado).
 * Reemplaza al antiguo DatosRegistroViewModel de la capa de presentación.
 */
public class RegistroUsuarioRequestDTO {

    private String nombre;
    private String username;
    private String email;
    private String password;

    public RegistroUsuarioRequestDTO() {
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
