package com.tallerwebi.product;

import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    ProductResponseDTO createProduct(ProductRequestDTO request, String ownerEmail);
    List<ProductResponseDTO> getProductsByOwner(String ownerEmail);

    /**
     * Reads a non-deleted product of the authenticated owner's brand (Anti-IDOR).
     */
    ProductResponseDTO getProductById(UUID id, String ownerEmail);

    /**
     * Updates a non-deleted product of the authenticated owner's brand, keeping the search-normalized name coherent.
     */
    ProductResponseDTO updateProduct(UUID id, ProductRequestDTO request, String ownerEmail);

    /**
     * Logical deletion: hides the product and deactivates (active = false, available = false) every menu item
     * that references it, keeping the historical reviews untouched.
     */
    void deleteProduct(UUID id, String ownerEmail);

    Product findById(UUID id);
}
