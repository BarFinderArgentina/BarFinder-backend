package com.tallerwebi.branch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuSectionDTO {
    private UUID id;
    private UUID menuId;
    private String name;
    private Integer orderIndex;

    @Builder.Default
    private List<MenuItemDTO> items = new ArrayList<>();
}
