package com.tallerwebi.search.dto;

import com.tallerwebi.search.MatchType;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchedSearchItemDTO {
    private String queryTerm;
    private String normalizedQueryTerm;

    private UUID menuItemId;
    private UUID productId;
    private String productName;

    private Double price;
    private MatchType matchType;

    private Double averageRating;
    private Long ratingsCount;
    private Double confidenceScore;
}
