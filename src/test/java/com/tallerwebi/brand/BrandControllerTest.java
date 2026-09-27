package com.tallerwebi.brand;

import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BrandControllerTest {

    @Mock
    private BrandService brandServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private BrandController brandController;

    @Test
    public void testLinkBrand() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(brandServiceMock.linkBrandToOwner(any(), eq("owner@bar.com"))).thenReturn(new BrandResponseDTO());

        ResponseEntity<BrandResponseDTO> res = brandController.linkBrand(jwtMock, new BrandRequestDTO());
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void testGetMyBrandSuccess() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(brandServiceMock.getBrandByOwner("owner@bar.com")).thenReturn(new BrandResponseDTO());

        ResponseEntity<BrandResponseDTO> res = brandController.getMyBrand(jwtMock);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void testGetMyBrandNotFound() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(brandServiceMock.getBrandByOwner("owner@bar.com")).thenReturn(null);

        ResponseEntity<BrandResponseDTO> res = brandController.getMyBrand(jwtMock);
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }
}
