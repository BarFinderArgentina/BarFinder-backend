package com.tallerwebi.user.dto;

import com.tallerwebi.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Output DTO with user profile attributes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {

    private UUID id;
    private String name;
    private String username;
    private String email;
    private String phone;
    private String birthDate;
    private String profilePictureUrl;
    private UserRole role;
    private UUID brandId;

    // Owner / Manager specific fields
    private String cuit;
    private String companyName;
    private String taxStatus;
    private String cbu;
    private String cuil;
}
