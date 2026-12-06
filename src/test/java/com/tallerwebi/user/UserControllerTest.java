package com.tallerwebi.user;

import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.GlobalExceptionHandler;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserService userServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private UserController userController;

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

        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .build();
    }

    @Test
    public void testGetMyProfileSuccess() {
        when(jwtMock.getClaimAsString("email")).thenReturn("user@test.com");
        UserResponseDTO profileDTO = new UserResponseDTO();
        profileDTO.setEmail("user@test.com");

        when(userServiceMock.getProfileByEmail("user@test.com")).thenReturn(profileDTO);

        ResponseEntity<UserResponseDTO> response = userController.getMyProfile(jwtMock);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("user@test.com", response.getBody().getEmail());
    }

    @Test
    public void testGetMyProfileNullJwt() {
        when(userServiceMock.getProfileByEmail(null)).thenThrow(new RuntimeException("User not found"));

        assertThrows(RuntimeException.class, () -> userController.getMyProfile(null));
    }

    @Test
    public void testUpdateMyProfileSuccess() {
        when(jwtMock.getClaimAsString("email")).thenReturn("user@test.com");

        UpdateProfileRequestDTO updateReq = new UpdateProfileRequestDTO();
        updateReq.setName("New Name");

        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setName("New Name");

        when(userServiceMock.updateProfile(eq("user@test.com"), any(UpdateProfileRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<?> response = userController.updateMyProfile(jwtMock, updateReq);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testUpdateMyProfileErrorHandling() {
        when(jwtMock.getClaimAsString("email")).thenReturn("user@test.com");
        when(userServiceMock.updateProfile(any(), any())).thenThrow(new RuntimeException("Update failed"));

        assertThrows(RuntimeException.class, () -> userController.updateMyProfile(jwtMock, new UpdateProfileRequestDTO()));
    }

    @Test
    @DisplayName("DELETE /api/v1/users/me tiene @PreAuthorize y retorna 204 No Content")
    public void testDeleteMyAccountSuccess() throws Exception {
        Method method = UserController.class.getMethod("deleteMyAccount", Jwt.class);
        PreAuthorize preAuth = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuth);
        assertEquals("hasAnyRole('CLIENTE', 'BAR', 'ENCARGADO')", preAuth.value());

        when(jwtMock.getClaimAsString("email")).thenReturn("user@test.com");

        mockMvc.perform(delete("/api/v1/users/me"))
                .andExpect(status().isNoContent());

        verify(userServiceMock).deleteCurrentUser("user@test.com");
    }

    @Test
    @DisplayName("DELETE /api/v1/users/me con reservas futuras activas de Owner retorna 409 CONFLICT")
    public void testDeleteMyAccountConflict409() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@bar.com");
        doThrow(new ConflictException("Cannot delete owner account with active future reservations."))
                .when(userServiceMock).deleteCurrentUser("owner@bar.com");

        mockMvc.perform(delete("/api/v1/users/me"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    @DisplayName("DELETE /api/v1/users/me con JWT residual de usuario eliminado retorna 403 FORBIDDEN")
    public void testDeleteMyAccountDeletedUserReturns403() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("deleted@test.com");
        doThrow(new AccessDeniedException("Access denied: User account has been deleted."))
                .when(userServiceMock).deleteCurrentUser("deleted@test.com");

        mockMvc.perform(delete("/api/v1/users/me"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("DELETE /api/v1/users/me de usuario no encontrado retorna 404 NOT FOUND")
    public void testDeleteMyAccountNotFound404() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("missing@test.com");
        doThrow(new ResourceNotFoundException("User not found"))
                .when(userServiceMock).deleteCurrentUser("missing@test.com");

        mockMvc.perform(delete("/api/v1/users/me"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
