package com.tallerwebi.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Input DTO to confirm user account with verification code sent by AWS Cognito.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountConfirmationRequestDTO {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    private String email;

    @NotBlank(message = "El código de confirmación es obligatorio")
    @JsonAlias({"codigo", "code", "confirmationCode"})
    private String code;
}
