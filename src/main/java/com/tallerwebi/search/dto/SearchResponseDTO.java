package com.tallerwebi.search.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchResponseDTO {
    private SearchQuerySummaryDTO query;
    private Integer page;
    private Integer size;
    private Long totalElements;
    private Integer totalPages;
    private List<BranchSearchResultDTO> results;
}
