package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import com.tallerwebi.shared.exception.BrandAlreadyExistsException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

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
    @DisplayName("linkBrandToOwner exitoso cuando no tiene marca previa")
    public void testLinkBrandToOwnerSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);
        when(brandRepositoryMock.save(any(Brand.class))).thenReturn(brand);

        BrandResponseDTO response = brandService.linkBrandToOwner(requestDTO, "owner@bar.com");
        assertNotNull(response);
        assertEquals("Cervecería Patagonia", response.getName());
    }

    @Test
    @DisplayName("linkBrandToOwner lanza BrandAlreadyExistsException (HTTP 409) si ya posee una marca")
    public void testLinkBrandToOwnerAlreadyExistsThrows() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);

        assertThrows(BrandAlreadyExistsException.class, () ->
                brandService.linkBrandToOwner(requestDTO, "owner@bar.com"));
    }

    @Test
    @DisplayName("linkBrandToOwner lanza AccessDeniedException (HTTP 403) si no es Owner")
    public void testLinkBrandToOwnerNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        assertThrows(AccessDeniedException.class, () -> brandService.linkBrandToOwner(requestDTO, "cust@bar.com"));
    }

    @Test
    @DisplayName("linkBrandToOwner lanza ResourceNotFoundException si el usuario no existe")
    public void testLinkBrandToOwnerUserNotFoundThrows() {
        when(userRepositoryMock.findByEmail("ghost@bar.com")).thenReturn(null);
        assertThrows(ResourceNotFoundException.class, () -> brandService.linkBrandToOwner(requestDTO, "ghost@bar.com"));
    }

    @Test
    @DisplayName("getBrandByOwner exitoso retorna la marca")
    public void testGetBrandByOwnerSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);

        BrandResponseDTO response = brandService.getBrandByOwner("owner@bar.com");
        assertNotNull(response);
        assertEquals("Cervecería Patagonia", response.getName());
    }

    @Test
    @DisplayName("getBrandByOwner cuando no tiene marca retorna null")
    public void testGetBrandByOwnerNotFoundReturnsNull() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        BrandResponseDTO response = brandService.getBrandByOwner("owner@bar.com");
        assertNull(response);
    }

    @Test
    @DisplayName("getBrandByOwner lanza AccessDeniedException si no es Owner")
    public void testGetBrandByOwnerNotOwnerThrows() {
        when(userRepositoryMock.findByEmail("cust@bar.com")).thenReturn(new Customer());
        assertThrows(AccessDeniedException.class, () -> brandService.getBrandByOwner("cust@bar.com"));
    }

    @Test
    @DisplayName("updateMyBrand actualiza nombre, logo y descripcion exitosamente")
    public void testUpdateMyBrandSuccess() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(brandRepositoryMock.update(any(Brand.class))).thenReturn(brand);

        com.tallerwebi.brand.dto.UpdateBrandRequestDTO dto = new com.tallerwebi.brand.dto.UpdateBrandRequestDTO(
                "Patagonia Updated", "https://img.com/logo.png", "New description");

        BrandResponseDTO updated = brandService.updateMyBrand(dto, "owner@bar.com");
        assertNotNull(updated);
        assertEquals("Patagonia Updated", brand.getName());
        assertEquals("https://img.com/logo.png", brand.getLogoUrl());
        assertEquals("New description", brand.getDescription());
    }

    @Test
    @DisplayName("updateMyBrand lanza ResourceNotFoundException cuando el owner no tiene marca")
    public void testUpdateMyBrandOwnerWithoutBrandThrowsNotFound() {
        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        com.tallerwebi.brand.dto.UpdateBrandRequestDTO dto = new com.tallerwebi.brand.dto.UpdateBrandRequestDTO(
                "Patagonia", "https://img.com/logo.png", "Desc");

        assertThrows(ResourceNotFoundException.class, () -> brandService.updateMyBrand(dto, "owner@bar.com"));
    }

    @Test
    @DisplayName("getPublicBrandById retorna datos publicos de la marca sin PII")
    public void testGetPublicBrandByIdSuccess() {
        when(brandRepositoryMock.findById(brand.getId())).thenReturn(brand);

        com.tallerwebi.brand.dto.PublicBrandResponseDTO res = brandService.getPublicBrandById(brand.getId());
        assertNotNull(res);
        assertEquals(brand.getId(), res.getId());
        assertEquals(brand.getName(), res.getName());
    }

    @Test
    @DisplayName("getPublicBrandById con ID inexistente lanza ResourceNotFoundException (404)")
    public void testGetPublicBrandByIdNotFoundThrows() {
        UUID nonExistentId = UUID.randomUUID();
        when(brandRepositoryMock.findById(nonExistentId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> brandService.getPublicBrandById(nonExistentId));
    }
}
