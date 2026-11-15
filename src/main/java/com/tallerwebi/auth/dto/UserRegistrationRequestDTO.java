package com.tallerwebi.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = "El nombre es obligatorio")
    @JsonAlias({"nombre", "name", "fullName", "nombreCompleto"})
    private String name;

    private String username;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    @JsonAlias({"telefono", "phone", "telefonoContacto"})
    private String phone;

    // Customer-specific fields
    @JsonAlias({"fechaNacimiento", "birthDate", "fecha_nacimiento"})
    private String birthDate;

    // Owner-specific fields
    @Pattern(regexp = "^$|^\\d{2}-?\\d{8}-?\\d{1}$", message = "Formato de CUIT inválido (debe tener 11 dígitos)")
    private String cuit;

    @JsonAlias({"razonSocial", "companyName", "company_name"})
    private String companyName;

    @JsonAlias({"condicionFiscal", "taxStatus", "tax_status"})
    private String taxStatus;

    @Pattern(regexp = "^$|^\\d{22}$", message = "El CBU debe contener 22 dígitos numéricos")
    private String cbu;

    @JsonAlias({"dniFrenteUrl", "idFrontUrl", "id_front_url"})
    private String idFrontUrl;

    @JsonAlias({"dniDorsoUrl", "idBackUrl", "id_back_url"})
    private String idBackUrl;

    @JsonAlias({"estatutoUrl", "bylawsUrl", "bylaws_url"})
    private String bylawsUrl;

    // Manager-specific fields
    @Pattern(regexp = "^$|^\\d{2}-?\\d{8}-?\\d{1}$", message = "Formato de CUIL inválido (debe tener 11 dígitos)")
    private String cuil;

    private String contactPhone;
}
