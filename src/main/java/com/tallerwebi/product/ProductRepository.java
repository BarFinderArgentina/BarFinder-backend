package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;

import java.util.List;
import java.util.UUID;

public interface ProductRepository {
    Product save(Product product);
    Product findById(UUID id);
    List<Product> findByBrand(Brand brand);
}
