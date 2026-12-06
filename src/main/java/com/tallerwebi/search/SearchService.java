package com.tallerwebi.search;

import com.tallerwebi.search.dto.SearchRequestDTO;
import com.tallerwebi.search.dto.SearchResponseDTO;

public interface SearchService {

    /**
     * Executes multi-item search with strict AND semantics and consistency ranking.
     *
     * @param request search request with list of items, page, and size
     * @return search response with query summary, pagination, and ranked branch results
     */
    SearchResponseDTO search(SearchRequestDTO request);
}
