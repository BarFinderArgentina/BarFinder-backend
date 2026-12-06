package com.tallerwebi.search.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchQuerySummaryDTO {
    private List<String> requestedItems;
    private List<String> normalizedItems;
}
