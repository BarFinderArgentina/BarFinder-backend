package com.tallerwebi.brand.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Public view of a brand (Anti-PII): never exposes the Owner (email, CUIT, CBU or documentation).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicBrandResponseDTO {
    private UUID id;
    private String name;
    private String logoUrl;
    private String description;
}
