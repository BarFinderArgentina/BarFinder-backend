package com.tallerwebi.search;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tallerwebi.search.dto.SearchQuerySummaryDTO;
import com.tallerwebi.search.dto.SearchRequestDTO;
import com.tallerwebi.search.dto.SearchResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class SearchControllerTest {

    private MockMvc mockMvc;

    @Mock
    private SearchService searchServiceMock;

    @InjectMocks
    private SearchController searchController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(searchController)
                .setControllerAdvice(new com.tallerwebi.shared.exception.GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Paso 1: POST /api/v1/search con payload válido retorna 200 OK y estructura SearchResponseDTO")
    void testSearch_ValidRequest_Returns200() throws Exception {
        SearchRequestDTO request = SearchRequestDTO.builder()
                .items(List.of("Negroni", "Hamburguesa"))
                .page(0)
                .size(20)
                .build();

        SearchResponseDTO mockResponse = SearchResponseDTO.builder()
                .query(SearchQuerySummaryDTO.builder()
                        .requestedItems(List.of("Negroni", "Hamburguesa"))
                        .normalizedItems(List.of("negroni", "hamburguesa"))
                        .build())
                .page(0)
                .size(20)
                .totalElements(1L)
                .totalPages(1)
                .results(Collections.emptyList())
                .build();

        when(searchServiceMock.search(any(SearchRequestDTO.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.query.requestedItems[0]").value("Negroni"))
                .andExpect(jsonPath("$.query.normalizedItems[0]").value("negroni"));
    }

    @Test
    @DisplayName("Paso 2: POST /api/v1/search con items vacío retorna 400 Bad Request")
    void testSearch_EmptyItems_Returns400() throws Exception {
        SearchRequestDTO request = SearchRequestDTO.builder()
                .items(Collections.emptyList())
                .page(0)
                .size(20)
                .build();

        mockMvc.perform(post("/api/v1/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Paso 2: POST /api/v1/search con página negativa retorna 400 Bad Request")
    void testSearch_NegativePage_Returns400() throws Exception {
        SearchRequestDTO request = SearchRequestDTO.builder()
                .items(List.of("Negroni"))
                .page(-1)
                .size(20)
                .build();

        mockMvc.perform(post("/api/v1/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Paso 2: POST /api/v1/search con tamaño menor o igual a cero retorna 400 Bad Request")
    void testSearch_ZeroSize_Returns400() throws Exception {
        SearchRequestDTO request = SearchRequestDTO.builder()
                .items(List.of("Negroni"))
                .page(0)
                .size(0)
                .build();

        mockMvc.perform(post("/api/v1/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
