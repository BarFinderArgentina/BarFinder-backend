package com.tallerwebi.visit.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMenuItemReviewDTO {

    @NotNull(message = "menuItemId is mandatory")
    private UUID menuItemId;

    @NotNull(message = "rating is mandatory")
    @Min(value = 1, message = "rating must be between 1 and 5")
    @Max(value = 5, message = "rating must be between 1 and 5")
    private Integer rating;

    @Size(max = 1000, message = "comment cannot exceed 1000 characters")
    private String comment;

    @Size(max = 500, message = "photoUrl cannot exceed 500 characters")
    private String photoUrl;
}
