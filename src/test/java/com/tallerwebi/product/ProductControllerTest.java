package com.tallerwebi.product;

import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest {

    @Mock
    private ProductService productServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private ProductController productController;

    @Test
    public void testCreateProduct() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(productServiceMock.createProduct(any(), eq("owner@bar.com"))).thenReturn(new ProductResponseDTO());

        ResponseEntity<ProductResponseDTO> res = productController.createProduct(jwtMock, new ProductRequestDTO());
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void testGetProducts() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(productServiceMock.getProductsByOwner("owner@bar.com")).thenReturn(List.of(new ProductResponseDTO()));

        ResponseEntity<List<ProductResponseDTO>> res = productController.getProducts(jwtMock);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, res.getBody().size());
    }
}
