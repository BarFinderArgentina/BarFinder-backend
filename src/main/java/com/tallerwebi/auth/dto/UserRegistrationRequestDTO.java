package com.tallerwebi.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Input DTO for registering a user (Customer, Owner, or Manager).
 * Supports both English and Spanish aliases for seamless API compatibility.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationRequestDTO {

    @JsonAlias({"nombre", "name", "fullName", "nombreCompleto"})
    private String name;

    private String username;

    private String email;

    private String password;

    @JsonAlias({"telefono", "phone", "telefonoContacto"})
    private String phone;

    // Customer-specific fields
    @JsonAlias({"fechaNacimiento", "birthDate", "fecha_nacimiento"})
    private String birthDate;

    // Owner-specific fields
    private String cuit;

    @JsonAlias({"razonSocial", "companyName", "company_name"})
    private String companyName;

    @JsonAlias({"condicionFiscal", "taxStatus", "tax_status"})
    private String taxStatus;

    private String cbu;

    @JsonAlias({"dniFrenteUrl", "idFrontUrl", "id_front_url"})
    private String idFrontUrl;

    @JsonAlias({"dniDorsoUrl", "idBackUrl", "id_back_url"})
    private String idBackUrl;

    @JsonAlias({"estatutoUrl", "bylawsUrl", "bylaws_url"})
    private String bylawsUrl;

    // Manager-specific fields
    private String cuil;

    private String contactPhone;
}
