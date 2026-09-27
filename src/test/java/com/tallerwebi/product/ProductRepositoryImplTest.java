package com.tallerwebi.product;

import com.tallerwebi.brand.Brand;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductRepositoryImplTest {

    @Mock
    private EntityManager entityManagerMock;

    @Mock
    private TypedQuery<Product> queryMock;

    @InjectMocks
    private ProductRepositoryImpl productRepository;

    @Test
    public void testSaveAndFindByIdAndFindByBrand() {
        Product p = new Product();
        p.setId(UUID.randomUUID());

        Product saved = productRepository.save(p);
        verify(entityManagerMock).persist(p);
        assertEquals(p, saved);

        when(entityManagerMock.find(Product.class, p.getId())).thenReturn(p);
        Product found = productRepository.findById(p.getId());
        assertEquals(p, found);

        Brand brand = new Brand();
        when(entityManagerMock.createQuery(anyString(), eq(Product.class))).thenReturn(queryMock);
        when(queryMock.setParameter("brand", brand)).thenReturn(queryMock);
        when(queryMock.getResultList()).thenReturn(List.of(p));

        List<Product> list = productRepository.findByBrand(brand);
        assertEquals(1, list.size());
    }
}
