package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.branch.MenuItem;

import java.util.List;
import java.util.UUID;

public interface ProductRepository {
    Product save(Product product);
    Product update(Product product);

    /**
     * Finds a product by ID. Logically deleted products are never returned (null).
     */
    Product findById(UUID id);

    /**
     * Lists the non-deleted products of a brand.
     */
    List<Product> findByBrand(Brand brand);

    /**
     * Lists every menu item (active or not) that references the given product.
     */
    List<MenuItem> findMenuItemsByProduct(Product product);
}
