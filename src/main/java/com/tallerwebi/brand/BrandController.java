package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/brands")
public class BrandController {

    private final BrandService brandService;

    @Autowired
    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @PostMapping
    public ResponseEntity<BrandResponseDTO> linkBrand(@AuthenticationPrincipal Jwt jwt, @RequestBody BrandRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BrandResponseDTO response = brandService.linkBrandToOwner(request, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<BrandResponseDTO> getMyBrand(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BrandResponseDTO response = brandService.getBrandByOwner(email);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}
