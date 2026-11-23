package com.tallerwebi.product;

import com.tallerwebi.product.dto.ProductRequestDTO;
import com.tallerwebi.product.dto.ProductResponseDTO;
import com.tallerwebi.shared.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest {

    @Mock
    private ProductService productServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private ProductController productController;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {
        HandlerMethodArgumentResolver authPrincipalResolver = new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.hasParameterAnnotation(AuthenticationPrincipal.class);
            }

            @Override
            public Object resolveArgument(MethodParameter parameter,
                                          ModelAndViewContainer mavContainer,
                                          NativeWebRequest webRequest,
                                          WebDataBinderFactory binderFactory) {
                return jwtMock;
            }
        };

        mockMvc = MockMvcBuilders.standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .build();
    }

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

    @Test
    @DisplayName("GET /api/v1/products tiene anotación @PreAuthorize('hasRole(\\'BAR\\')')")
    public void testGetProductsHasPreAuthorizeBarRole() throws NoSuchMethodException {
        Method method = ProductController.class.getMethod("getProducts", Jwt.class);
        PreAuthorize preAuth = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuth, "Debe tener @PreAuthorize");
        assertEquals("hasRole('BAR')", preAuth.value());
    }

    @Test
    @DisplayName("GET /api/v1/products con rol CLIENTE retorna 403 FORBIDDEN")
    public void testGetProductsAccessDeniedReturns403() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("cliente@test.com");
        when(productServiceMock.getProductsByOwner("cliente@test.com"))
                .thenThrow(new AccessDeniedException("Access Denied: Only Bar Owners can view products."));

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} retorna 200 OK para owner")
    public void testGetProductByIdSuccess() throws Exception {
        UUID prodId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        ProductResponseDTO res = new ProductResponseDTO();
        res.setId(prodId);
        res.setName("IPA");
        when(productServiceMock.getProductById(prodId, "owner@bar.com")).thenReturn(res);

        mockMvc.perform(get("/api/v1/products/{id}", prodId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(prodId.toString()))
                .andExpect(jsonPath("$.name").value("IPA"));
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} retorna 200 OK")
    public void testUpdateProductSuccess() throws Exception {
        UUID prodId = UUID.randomUUID();
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        ProductRequestDTO dto = new ProductRequestDTO();
        dto.setName("Updated IPA");
        dto.setCategory(ProductCategory.DRINK);
        dto.setType(ProductType.INDIVIDUAL);

        ProductResponseDTO res = new ProductResponseDTO();
        res.setId(prodId);
        res.setName("Updated IPA");

        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(productServiceMock.updateProduct(eq(prodId), any(), eq("owner@bar.com")))
                .thenReturn(res);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/v1/products/{id}", prodId)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated IPA"));
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} retorna 204 No Content")
    public void testDeleteProductSuccess() throws Exception {
        UUID prodId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/products/{id}", prodId))
                .andExpect(status().isNoContent());
    }
}
