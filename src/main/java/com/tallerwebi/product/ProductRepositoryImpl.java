package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.branch.MenuItem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository("productRepository")
public class ProductRepositoryImpl implements ProductRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Product save(Product product) {
        entityManager.persist(product);
        return product;
    }

    @Override
    public Product update(Product product) {
        return entityManager.merge(product);
    }

    @Override
    public Product findById(UUID id) {
        Product product = entityManager.find(Product.class, id);
        if (product != null && Boolean.TRUE.equals(product.getDeleted())) {
            return null;
        }
        return product;
    }

    @Override
    public List<Product> findByBrand(Brand brand) {
        return entityManager.createQuery("SELECT p FROM Product p WHERE p.brand = :brand AND p.deleted = false", Product.class)
                .setParameter("brand", brand)
                .getResultList();
    }

    @Override
    public List<MenuItem> findMenuItemsByProduct(Product product) {
        return entityManager.createQuery("SELECT mi FROM MenuItem mi WHERE mi.product = :product", MenuItem.class)
                .setParameter("product", product)
                .getResultList();
    }
}
