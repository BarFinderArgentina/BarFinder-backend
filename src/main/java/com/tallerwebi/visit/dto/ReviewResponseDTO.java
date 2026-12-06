package com.tallerwebi.visit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponseDTO {
    private UUID id;
    private UUID visitId;
    private UUID menuItemId;
    private String menuItemName;
    private UUID branchId;
    private String branchName;
    private Integer rating;
    private String comment;
    private String photoUrl;
    private LocalDateTime createdAt;
}
