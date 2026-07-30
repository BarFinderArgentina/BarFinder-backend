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
    private String telefono;

    // Campos especificos de Cliente
    private String fechaNacimiento;

    // Campos especificos de Dueno
    private String cuit;
    private String razonSocial;
    private String condicionFiscal;
    private String cbu;
    private String dniFrenteUrl;
    private String dniDorsoUrl;
    private String estatutoUrl;

    // Campos especificos de Encargado
    private String cuil;
    private String telefonoContacto;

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

    public String getTelefono() { return telefono != null ? telefono : telefonoContacto; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getCuit() { return cuit; }
    public void setCuit(String cuit) { this.cuit = cuit; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getCondicionFiscal() { return condicionFiscal; }
    public void setCondicionFiscal(String condicionFiscal) { this.condicionFiscal = condicionFiscal; }

    public String getCbu() { return cbu; }
    public void setCbu(String cbu) { this.cbu = cbu; }

    public String getDniFrenteUrl() { return dniFrenteUrl; }
    public void setDniFrenteUrl(String dniFrenteUrl) { this.dniFrenteUrl = dniFrenteUrl; }

    public String getDniDorsoUrl() { return dniDorsoUrl; }
    public void setDniDorsoUrl(String dniDorsoUrl) { this.dniDorsoUrl = dniDorsoUrl; }

    public String getEstatutoUrl() { return estatutoUrl; }
    public void setEstatutoUrl(String estatutoUrl) { this.estatutoUrl = estatutoUrl; }

    public String getCuil() { return cuil; }
    public void setCuil(String cuil) { this.cuil = cuil; }

    public String getTelefonoContacto() { return telefonoContacto; }
    public void setTelefonoContacto(String telefonoContacto) { this.telefonoContacto = telefonoContacto; }
}
