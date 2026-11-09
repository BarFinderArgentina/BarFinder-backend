package com.tallerwebi.search.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchRequestDTO {

    @NotNull(message = "Items list cannot be null")
    @NotEmpty(message = "Items list cannot be empty")
    private List<String> items;

    @Builder.Default
    @PositiveOrZero(message = "Page must be greater than or equal to 0")
    private Integer page = 0;

    @Builder.Default
    @Positive(message = "Size must be greater than 0")
    private Integer size = 20;
}
