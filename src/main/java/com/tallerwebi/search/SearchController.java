package com.tallerwebi.search;

import com.tallerwebi.search.dto.SearchRequestDTO;
import com.tallerwebi.search.dto.SearchResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final SearchService searchService;

    @Autowired
    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping
    @PreAuthorize("permitAll()")
    public ResponseEntity<SearchResponseDTO> search(@Valid @RequestBody SearchRequestDTO request) {
        SearchResponseDTO response = searchService.search(request);
        return ResponseEntity.ok(response);
    }
}
