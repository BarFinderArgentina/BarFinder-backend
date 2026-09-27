package com.tallerwebi.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Input DTO for changing user password.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequestDTO {

    @NotBlank(message = "Current password is required")
    @JsonAlias({"passwordActual", "currentPassword"})
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @JsonAlias({"nuevaPassword", "newPassword"})
    private String newPassword;
}
