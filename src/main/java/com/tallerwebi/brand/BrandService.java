package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;

public interface BrandService {
    BrandResponseDTO linkBrandToOwner(BrandRequestDTO request, String ownerEmail);
    BrandResponseDTO getBrandByOwner(String ownerEmail);
}
