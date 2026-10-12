package com.tallerwebi.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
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

    private String email;

    @JsonAlias({"codigo", "code", "confirmationCode"})
    private String code;
}
