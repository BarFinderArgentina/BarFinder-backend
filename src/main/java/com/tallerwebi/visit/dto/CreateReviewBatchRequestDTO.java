package com.tallerwebi.visit.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReviewBatchRequestDTO {

    @NotNull(message = "visitId is mandatory")
    private UUID visitId;

    @NotEmpty(message = "reviews list cannot be empty")
    @Valid
    private List<CreateMenuItemReviewDTO> reviews;
}
