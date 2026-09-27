package com.tallerwebi.user.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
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

    private String cuit;

    @JsonAlias({"razonSocial", "companyName"})
    private String companyName;

    @JsonAlias({"condicionFiscal", "taxStatus"})
    private String taxStatus;

    private String cbu;

    private String cuil;
}
