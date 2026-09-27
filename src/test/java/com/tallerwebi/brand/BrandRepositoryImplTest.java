package com.tallerwebi.brand;

import com.tallerwebi.user.Owner;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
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
public class BrandRepositoryImplTest {

    @Mock
    private EntityManager entityManagerMock;

    @Mock
    private TypedQuery<Brand> queryMock;

    @InjectMocks
    private BrandRepositoryImpl brandRepository;

    @Test
    public void testSaveAndFindByIdAndUpdateAndFindAll() {
        Brand brand = new Brand();
        brand.setId(UUID.randomUUID());

        Brand saved = brandRepository.save(brand);
        verify(entityManagerMock).persist(brand);
        assertEquals(brand, saved);

        when(entityManagerMock.find(Brand.class, brand.getId())).thenReturn(brand);
        assertEquals(brand, brandRepository.findById(brand.getId()));

        when(entityManagerMock.merge(brand)).thenReturn(brand);
        assertEquals(brand, brandRepository.update(brand));

        when(entityManagerMock.createQuery("SELECT b FROM Brand b", Brand.class)).thenReturn(queryMock);
        when(queryMock.getResultList()).thenReturn(List.of(brand));
        assertEquals(1, brandRepository.findAll().size());
    }

    @Test
    public void testFindByNameAndFindByOwner() {
        Brand brand = new Brand();
        Owner owner = new Owner();

        when(entityManagerMock.createQuery(anyString(), eq(Brand.class))).thenReturn(queryMock);
        when(queryMock.setParameter(anyString(), any())).thenReturn(queryMock);
        when(queryMock.getSingleResult()).thenReturn(brand);

        assertEquals(brand, brandRepository.findByName("Patagonia"));
        assertEquals(brand, brandRepository.findByOwner(owner));
    }

    @Test
    public void testFindByNameAndFindByOwnerNotFoundReturnsNull() {
        when(entityManagerMock.createQuery(anyString(), eq(Brand.class))).thenReturn(queryMock);
        when(queryMock.setParameter(anyString(), any())).thenReturn(queryMock);
        when(queryMock.getSingleResult()).thenThrow(new NoResultException());

        assertNull(brandRepository.findByName("Unknown"));
        assertNull(brandRepository.findByOwner(new Owner()));
    }
}
