package com.tallerwebi.product;

import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<ProductResponseDTO> createProduct(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProductRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        ProductResponseDTO response = productService.createProduct(request, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<List<ProductResponseDTO>> getProducts(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        List<ProductResponseDTO> response = productService.getProductsByOwner(email);
        return ResponseEntity.ok(response);
    }
}
