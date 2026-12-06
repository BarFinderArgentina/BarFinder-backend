package com.tallerwebi.brand;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tallerwebi.brand.dto.BrandRequestDTO;
import com.tallerwebi.brand.dto.BrandResponseDTO;
import com.tallerwebi.shared.exception.BrandAlreadyExistsException;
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
import org.springframework.http.MediaType;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class BrandControllerTest {

    @Mock
    private BrandService brandServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private BrandController brandController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();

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

        mockMvc = MockMvcBuilders.standaloneSetup(brandController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .build();
    }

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

    @Test
    @DisplayName("GET /api/v1/brands/me tiene anotación @PreAuthorize('hasRole(\\'BAR\\')')")
    public void testGetMyBrandHasPreAuthorizeBarRole() throws NoSuchMethodException {
        Method method = BrandController.class.getMethod("getMyBrand", Jwt.class);
        PreAuthorize preAuth = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuth, "Debe tener @PreAuthorize");
        assertEquals("hasRole('BAR')", preAuth.value());
    }

    @Test
    @DisplayName("GET /api/v1/brands/me con usuario sin rol BAR retorna 403 FORBIDDEN")
    public void testGetMyBrandAccessDeniedReturns403() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("cliente@test.com");
        when(brandServiceMock.getBrandByOwner("cliente@test.com"))
                .thenThrow(new AccessDeniedException("Access Denied: This action is exclusively for Bar Owner profiles."));

        mockMvc.perform(get("/api/v1/brands/me"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @DisplayName("POST /api/v1/brands cuando el dueño ya tiene marca retorna 409 CONFLICT")
    public void testLinkBrandAlreadyExistsReturns409() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(brandServiceMock.linkBrandToOwner(any(), eq("owner@bar.com")))
                .thenThrow(new BrandAlreadyExistsException("El dueño ya posee una marca registrada."));

        BrandRequestDTO requestDTO = new BrandRequestDTO();
        requestDTO.setName("Segunda Marca");

        mockMvc.perform(post("/api/v1/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    @DisplayName("PUT /api/v1/brands/me tiene anotación @PreAuthorize('hasRole(\\'BAR\\')')")
    public void testUpdateMyBrandHasPreAuthorizeBarRole() throws NoSuchMethodException {
        Method method = BrandController.class.getMethod("updateMyBrand", Jwt.class, com.tallerwebi.brand.dto.UpdateBrandRequestDTO.class);
        PreAuthorize preAuth = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuth, "Debe tener @PreAuthorize");
        assertEquals("hasRole('BAR')", preAuth.value());
    }

    @Test
    @DisplayName("PUT /api/v1/brands/me actualiza exitosamente y retorna 200 OK")
    public void testUpdateMyBrandSuccess() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(brandServiceMock.updateMyBrand(any(), eq("owner@bar.com"))).thenReturn(new BrandResponseDTO());

        com.tallerwebi.brand.dto.UpdateBrandRequestDTO dto = new com.tallerwebi.brand.dto.UpdateBrandRequestDTO("New Name", null, "Desc");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/v1/brands/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/brands/{id} retorna datos publicos de la marca (200 OK)")
    public void testGetPublicBrandByIdSuccess() throws Exception {
        UUID brandId = UUID.randomUUID();
        when(brandServiceMock.getPublicBrandById(brandId))
                .thenReturn(com.tallerwebi.brand.dto.PublicBrandResponseDTO.builder().id(brandId).name("Public Brand").build());

        mockMvc.perform(get("/api/v1/brands/{id}", brandId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(brandId.toString()))
                .andExpect(jsonPath("$.name").value("Public Brand"));
    }
}
