package com.tallerwebi.branch.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignManagerRequestDTO {

    @NotBlank(message = "El email del encargado es obligatorio")
    @Email(message = "El formato de email es inválido")
    private String managerEmail;
}
