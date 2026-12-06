package com.tallerwebi.visit.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReviewRequestDTO {

    @NotNull(message = "visitId is mandatory")
    private UUID visitId;

    @NotNull(message = "menuItemId is mandatory")
    private UUID menuItemId;

    @NotNull(message = "rating is mandatory")
    @Min(value = 1, message = "rating must be at least 1")
    @Max(value = 5, message = "rating cannot exceed 5")
    private Integer rating;

    @jakarta.validation.constraints.Size(max = 1000, message = "comment cannot exceed 1000 characters")
    private String comment;

    @jakarta.validation.constraints.Size(max = 500, message = "photoUrl cannot exceed 500 characters")
    private String photoUrl;
}
