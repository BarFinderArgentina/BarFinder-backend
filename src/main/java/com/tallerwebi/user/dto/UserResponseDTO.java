package com.tallerwebi.user.dto;

import com.tallerwebi.user.UserRole;
import java.util.UUID;

/**
 * Output DTO with user profile attributes.
 */
public class UserResponseDTO {

    private UUID id;
    private String name;
    private String username;
    private String email;
    private String phone;
    private String birthDate;
    private String profilePictureUrl;
    private UserRole role;
    private UUID brandId; // Applies if Owner

    // Owner / Manager specific fields
    private String cuit;
    private String companyName;
    private String taxStatus;
    private String cbu;
    private String cuil;

    public UserResponseDTO() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Backwards compatibility alias getter/setter
    public String getNombre() { return name; }
    public void setNombre(String nombre) { this.name = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getTelefono() { return phone; }
    public void setTelefono(String telefono) { this.phone = telefono; }

    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }

    public String getFechaNacimiento() { return birthDate; }
    public void setFechaNacimiento(String fechaNacimiento) { this.birthDate = fechaNacimiento; }

    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }

    public String getFotoPerfilUrl() { return profilePictureUrl; }
    public void setFotoPerfilUrl(String fotoPerfilUrl) { this.profilePictureUrl = fotoPerfilUrl; }
    public String getUrlFotoPerfil() { return profilePictureUrl; }
    public void setUrlFotoPerfil(String urlFotoPerfil) { this.profilePictureUrl = urlFotoPerfil; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public UserRole getRol() { return role; }

    public UUID getBrandId() { return brandId; }
    public void setBrandId(UUID brandId) { this.brandId = brandId; }

    public UUID getLocalId() { return brandId; }
    public void setLocalId(UUID localId) { this.brandId = localId; }

    public String getCuit() { return cuit; }
    public void setCuit(String cuit) { this.cuit = cuit; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getRazonSocial() { return companyName; }
    public void setRazonSocial(String razonSocial) { this.companyName = razonSocial; }

    public String getTaxStatus() { return taxStatus; }
    public void setTaxStatus(String taxStatus) { this.taxStatus = taxStatus; }

    public String getCondicionFiscal() { return taxStatus; }
    public void setCondicionFiscal(String condicionFiscal) { this.taxStatus = condicionFiscal; }

    public String getCbu() { return cbu; }
    public void setCbu(String cbu) { this.cbu = cbu; }

    public String getCuil() { return cuil; }
    public void setCuil(String cuil) { this.cuil = cuil; }
}
