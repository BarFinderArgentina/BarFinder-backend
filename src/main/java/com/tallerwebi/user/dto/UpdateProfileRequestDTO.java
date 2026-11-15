package com.tallerwebi.user.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Input DTO for updating user profile info.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequestDTO {

    @JsonAlias({"nombre", "name"})
    private String name;

    private String username;

    @JsonAlias({"telefono", "phone"})
    private String phone;

    @JsonAlias({"fechaNacimiento", "birthDate"})
    private String birthDate;

    @JsonAlias({"fotoPerfilUrl", "urlFotoPerfil", "profilePictureUrl"})
    private String profilePictureUrl;

    @Pattern(regexp = "^$|^\\d{2}-?\\d{8}-?\\d{1}$", message = "Formato de CUIT inválido (debe tener 11 dígitos)")
    private String cuit;

    @JsonAlias({"razonSocial", "companyName"})
    private String companyName;

    @JsonAlias({"condicionFiscal", "taxStatus"})
    private String taxStatus;

    @Pattern(regexp = "^$|^\\d{22}$", message = "El CBU debe contener 22 dígitos numéricos")
    private String cbu;

    @Pattern(regexp = "^$|^\\d{2}-?\\d{8}-?\\d{1}$", message = "Formato de CUIL inválido (debe tener 11 dígitos)")
    private String cuil;
}
