package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;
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
    public Product findById(UUID id) {
        return entityManager.find(Product.class, id);
    }

    @Override
    public List<Product> findByBrand(Brand brand) {
        return entityManager.createQuery("SELECT p FROM Product p WHERE p.brand = :brand", Product.class)
                .setParameter("brand", brand)
                .getResultList();
    }
}
