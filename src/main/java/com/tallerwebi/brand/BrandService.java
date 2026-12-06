package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import com.tallerwebi.brand.dto.PublicBrandResponseDTO;
import com.tallerwebi.brand.dto.UpdateBrandRequestDTO;

import java.util.UUID;

public interface BrandService {
    BrandResponseDTO linkBrandToOwner(BrandRequestDTO request, String ownerEmail);
    BrandResponseDTO getBrandByOwner(String ownerEmail);

    /**
     * Updates the name, logo and description of the authenticated owner's brand.
     */
    BrandResponseDTO updateMyBrand(UpdateBrandRequestDTO request, String ownerEmail);

    /**
     * Public view of a brand (no Owner data).
     */
    PublicBrandResponseDTO getPublicBrandById(UUID id);
}
