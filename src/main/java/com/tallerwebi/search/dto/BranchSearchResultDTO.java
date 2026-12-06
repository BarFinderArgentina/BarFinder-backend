package com.tallerwebi.search.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchSearchResultDTO {
    private UUID branchId;
    private String branchName;
    private String address;
    private String locality;

    private boolean completeConfidence;
    private Integer reviewedItemsCount;
    private Integer requestedItemsCount;
    private Double branchSearchScore;

    private List<MatchedSearchItemDTO> matchedItems;
}
