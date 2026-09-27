package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BrandServiceImplTest {

    @Mock
    private BrandRepository brandRepositoryMock;

    @Mock
    private UserRepository userRepositoryMock;

    @InjectMocks
    private BrandServiceImpl brandService;

    private Owner owner;
    private Brand brand;
    private BrandRequestDTO requestDTO;

    @BeforeEach
    public void setUp() {
        owner = new Owner();
        owner.setId(UUID.randomUUID());
        owner.setEmail("owner@bar.com");

        brand = new Brand();
        brand.setId(UUID.randomUUID());
        brand.setName("Cervecería Patagonia");
        brand.setOwner(owner);

        requestDTO = new BrandRequestDTO();
        requestDTO.setName("Cervecería Patagonia");
    }

    @Test
    public void testLinkBrandToOwnerSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.save(any(Brand.class))).thenReturn(brand);

        BrandResponseDTO response = brandService.linkBrandToOwner(requestDTO, "owner@bar.com");
        assertNotNull(response);
        assertEquals("Cervecería Patagonia", response.getName());
    }

    @Test
    public void testLinkBrandToOwnerNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        assertThrows(RuntimeException.class, () -> brandService.linkBrandToOwner(requestDTO, "cust@bar.com"));
    }

    @Test
    public void testGetBrandByOwnerSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);

        BrandResponseDTO response = brandService.getBrandByOwner("owner@bar.com");
        assertNotNull(response);
        assertEquals("Cervecería Patagonia", response.getName());
    }

    @Test
    public void testGetBrandByOwnerNotFoundReturnsNull() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        BrandResponseDTO response = brandService.getBrandByOwner("owner@bar.com");
        assertNull(response);
    }

    @Test
    public void testGetBrandByOwnerNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        assertThrows(RuntimeException.class, () -> brandService.getBrandByOwner("cust@bar.com"));
    }
}
