package com.tallerwebi.branch.dto;

import com.tallerwebi.branch.EstablishmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Public, read-only view of a branch (Anti-PII).
 * It intentionally has NO {@code qrToken} (physical check-in secret) and NO {@code managerEmail} (staff PII),
 * so it can be served from an unauthenticated endpoint.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicBranchResponseDTO {
    private UUID id;
    private String name;
    private UUID brandId;
    private String brandName;
    private EstablishmentType establishmentType;
    private String addressText;
    private String locality;
    private Double latitude;
    private Double longitude;
    private Long capacity;
    private Boolean acceptsReservations;
    private Integer reservationToleranceMinutes;

    @Builder.Default
    private List<String> vibeTags = new ArrayList<>();
}
