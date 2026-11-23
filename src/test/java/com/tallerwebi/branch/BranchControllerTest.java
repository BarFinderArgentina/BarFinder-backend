package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.AssignManagerRequestDTO;
import com.tallerwebi.branch.dto.BranchRequestDTO;
import com.tallerwebi.branch.dto.BranchResponseDTO;
import com.tallerwebi.shared.exception.ConflictException;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class BranchControllerTest {

    @Mock
    private BranchService branchServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private BranchController branchController;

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

        mockMvc = MockMvcBuilders.standaloneSetup(branchController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .build();
    }

    @Test
    public void testCreateBranch() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        BranchResponseDTO res = new BranchResponseDTO();
        when(branchServiceMock.createBranch(any(), eq("owner@bar.com"))).thenReturn(res);

        ResponseEntity<BranchResponseDTO> response = branchController.createBranch(jwtMock, new BranchRequestDTO());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetBranches() {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(branchServiceMock.getBranches("owner@bar.com")).thenReturn(List.of(new BranchResponseDTO()));

        ResponseEntity<List<BranchResponseDTO>> response = branchController.getBranches(jwtMock);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    public void testEditBranch() {
        UUID id = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(branchServiceMock.editBranch(eq(id), any(), eq("owner@bar.com"))).thenReturn(new BranchResponseDTO());

        ResponseEntity<BranchResponseDTO> response = branchController.editBranch(jwtMock, id, new BranchRequestDTO());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/v1/branches tiene anotación @PreAuthorize('hasRole(\\'BAR\\')')")
    public void testGetBranchesHasPreAuthorizeBarRole() throws NoSuchMethodException {
        Method method = BranchController.class.getMethod("getBranches", Jwt.class);
        PreAuthorize preAuth = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuth, "Debe tener @PreAuthorize");
        assertEquals("hasRole('BAR')", preAuth.value());
    }

    @Test
    @DisplayName("GET /api/v1/branches con rol CLIENTE retorna 403 FORBIDDEN")
    public void testGetBranchesAccessDeniedReturns403() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("cliente@test.com");
        when(branchServiceMock.getBranches("cliente@test.com"))
                .thenThrow(new AccessDeniedException("Access Denied: Action is exclusively for Bar Owners."));

        mockMvc.perform(get("/api/v1/branches"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @DisplayName("PUT /api/v1/branches/{id}/manager asigna encargado y retorna 200 OK")
    public void testAssignManager() {
        UUID id = UUID.randomUUID();
        AssignManagerRequestDTO req = AssignManagerRequestDTO.builder().managerEmail("manager@bar.com").build();
        BranchResponseDTO res = new BranchResponseDTO();

        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        when(branchServiceMock.assignManager(eq(id), any(), eq("owner@bar.com"))).thenReturn(res);

        ResponseEntity<BranchResponseDTO> response = branchController.assignManager(jwtMock, id, req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(res, response.getBody());
    }

    @Test
    @DisplayName("DELETE /api/v1/branches/{id}/manager desasigna encargado y retorna 204 No Content")
    public void testRemoveManager() {
        UUID id = UUID.randomUUID();

        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");

        ResponseEntity<Void> response = branchController.removeManager(jwtMock, id);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(branchServiceMock).removeManager(id, "owner@bar.com");
    }

    @Test
    @DisplayName("Endpoints de manager tienen @PreAuthorize('hasRole(\\'BAR\\')')")
    public void testManagerEndpointsPreAuthorize() throws NoSuchMethodException {
        Method assignMethod = BranchController.class.getMethod("assignManager", Jwt.class, UUID.class, AssignManagerRequestDTO.class);
        PreAuthorize assignPreAuth = assignMethod.getAnnotation(PreAuthorize.class);
        assertNotNull(assignPreAuth);
        assertEquals("hasRole('BAR')", assignPreAuth.value());

        Method removeMethod = BranchController.class.getMethod("removeManager", Jwt.class, UUID.class);
        PreAuthorize removePreAuth = removeMethod.getAnnotation(PreAuthorize.class);
        assertNotNull(removePreAuth);
        assertEquals("hasRole('BAR')", removePreAuth.value());
    }

    @Test
    @DisplayName("GET /api/v1/branches/{id} retorna ficha publica y NO expone qrToken ni managerEmail")
    public void testGetPublicBranchById_DoesNotExposeSensitiveFields() throws Exception {
        UUID branchId = UUID.randomUUID();
        com.tallerwebi.branch.dto.PublicBranchResponseDTO publicDTO = com.tallerwebi.branch.dto.PublicBranchResponseDTO.builder()
                .id(branchId)
                .name("Bar Publico")
                .establishmentType(EstablishmentType.BAR)
                .capacity(100L)
                .acceptsReservations(true)
                .reservationToleranceMinutes(15)
                .vibeTags(List.of("Rock", "Cerveza"))
                .build();

        when(branchServiceMock.getPublicBranchById(branchId)).thenReturn(publicDTO);

        mockMvc.perform(get("/api/v1/branches/{id}", branchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(branchId.toString()))
                .andExpect(jsonPath("$.name").value("Bar Publico"))
                .andExpect(jsonPath("$.qrToken").doesNotExist())
                .andExpect(jsonPath("$.managerEmail").doesNotExist());
    }

    @Test
    @DisplayName("DELETE /api/v1/branches/{id} tiene @PreAuthorize('hasRole(\\'BAR\\')') y retorna 204")
    public void testDeleteBranchSuccess() throws Exception {
        Method method = BranchController.class.getMethod("deleteBranch", Jwt.class, UUID.class);
        PreAuthorize preAuth = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuth);
        assertEquals("hasRole('BAR')", preAuth.value());

        UUID branchId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/branches/{id}", branchId))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/v1/branches/{id} con reservas futuras activas retorna 409 CONFLICT")
    public void testDeleteBranchConflict() throws Exception {
        UUID branchId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        doThrow(new ConflictException("Cannot delete branch with active future reservations."))
                .when(branchServiceMock).deleteBranch(branchId, "owner@bar.com");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/branches/{id}", branchId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }
}
