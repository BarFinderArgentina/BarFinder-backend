package com.tallerwebi.visit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemRatingStatsDTO {
    private UUID menuItemId;
    private Double averageRating;
    private Long ratingsCount;
    private Double confidenceScore;
}
