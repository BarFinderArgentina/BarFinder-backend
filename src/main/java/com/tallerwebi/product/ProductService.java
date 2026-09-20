package com.tallerwebi.product;

import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    ProductResponseDTO createProduct(ProductRequestDTO request, String ownerEmail);
    List<ProductResponseDTO> getProductsByOwner(String ownerEmail);
    Product findById(UUID id);
}
