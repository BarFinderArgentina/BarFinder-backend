package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import com.tallerwebi.brand.dto.PublicBrandResponseDTO;
import com.tallerwebi.brand.dto.UpdateBrandRequestDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/brands")
public class BrandController {

    private final BrandService brandService;

    @Autowired
    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @PostMapping
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<BrandResponseDTO> linkBrand(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BrandRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BrandResponseDTO response = brandService.linkBrandToOwner(request, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<BrandResponseDTO> getMyBrand(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BrandResponseDTO response = brandService.getBrandByOwner(email);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    /**
     * Updates the name, logo and description of the authenticated owner's brand.
     */
    @PutMapping("/me")
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<BrandResponseDTO> updateMyBrand(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateBrandRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        return ResponseEntity.ok(brandService.updateMyBrand(request, email));
    }

    /**
     * Public brand profile. Exposes no Owner data (the literal {@code /me} mapping always wins over this one).
     */
    @GetMapping("/{id}")
    public ResponseEntity<PublicBrandResponseDTO> getPublicBrand(@PathVariable UUID id) {
        return ResponseEntity.ok(brandService.getPublicBrandById(id));
    }
}
