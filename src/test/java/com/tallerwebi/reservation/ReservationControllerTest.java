package com.tallerwebi.reservation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tallerwebi.reservation.dto.ReservationRequestDTO;
import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.reservation.dto.UpdateReservationStatusRequestDTO;
import com.tallerwebi.shared.exception.GlobalExceptionHandler;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class ReservationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReservationService reservationServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private ReservationController reservationController;

    private ObjectMapper objectMapper;
    private boolean provideAuth = true;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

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
                return provideAuth ? jwtMock : null;
            }
        };

        mockMvc = MockMvcBuilders.standaloneSetup(reservationController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/reservations crea reserva y retorna 201 CREATED")
    public void testCreateReservation() throws Exception {
        ReservationRequestDTO req = ReservationRequestDTO.builder()
                .branchId(UUID.randomUUID())
                .partySize(4)
                .reservationDateTime(LocalDateTime.now().plusDays(1))
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.createReservation(any(), eq("cust@test.com")))
                .thenReturn(ReservationResponseDTO.builder().build());

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /api/v1/reservations retorna lista de reservas")
    public void testGetReservations() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.getCustomerReservations("cust@test.com"))
                .thenReturn(List.of(ReservationResponseDTO.builder().build()));

        mockMvc.perform(get("/api/v1/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("PATCH /api/v1/reservations/{id}/status exitoso retorna 200 OK y DTO actualizado")
    public void testUpdateReservationStatus_Success() throws Exception {
        UUID resId = UUID.randomUUID();
        UpdateReservationStatusRequestDTO request = new UpdateReservationStatusRequestDTO("CONFIRMED");

        ReservationResponseDTO responseDTO = ReservationResponseDTO.builder()
                .id(resId)
                .status(ReservationStatus.CONFIRMED)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.updateReservationStatus(resId, ReservationStatus.CONFIRMED, "cust@test.com"))
                .thenReturn(responseDTO);

        mockMvc.perform(patch("/api/v1/reservations/{id}/status", resId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(resId.toString()))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("PATCH /api/v1/reservations/{id}/status sin JWT retorna 401 Unauthorized")
    public void testUpdateReservationStatus_Unauthenticated_Returns401() throws Exception {
        provideAuth = false;
        UUID resId = UUID.randomUUID();
        UpdateReservationStatusRequestDTO request = new UpdateReservationStatusRequestDTO("CONFIRMED");

        mockMvc.perform(patch("/api/v1/reservations/{id}/status", resId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    @DisplayName("PATCH /api/v1/reservations/{id}/status con transición inválida retorna 400 Bad Request")
    public void testUpdateReservationStatus_InvalidTransition_Returns400() throws Exception {
        UUID resId = UUID.randomUUID();
        UpdateReservationStatusRequestDTO request = new UpdateReservationStatusRequestDTO("PENDING");

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.updateReservationStatus(resId, ReservationStatus.PENDING, "cust@test.com"))
                .thenThrow(new IllegalArgumentException("Transición de estado inválida"));

        mockMvc.perform(patch("/api/v1/reservations/{id}/status", resId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("PATCH /api/v1/reservations/{id}/status con reserva inexistente retorna 404 Not Found")
    public void testUpdateReservationStatus_NotFound_Returns404() throws Exception {
        UUID resId = UUID.randomUUID();
        UpdateReservationStatusRequestDTO request = new UpdateReservationStatusRequestDTO("CONFIRMED");

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.updateReservationStatus(resId, ReservationStatus.CONFIRMED, "cust@test.com"))
                .thenThrow(new ResourceNotFoundException("Reserva no encontrada"));

        mockMvc.perform(patch("/api/v1/reservations/{id}/status", resId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("GET /api/v1/branches/{branchId}/reservations retorna 200 OK")
    public void testGetBranchReservations_Success() throws Exception {
        UUID branchId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("owner@test.com");
        when(reservationServiceMock.getBranchReservations(eq(branchId), any(), any(), eq("owner@test.com")))
                .thenReturn(List.of(ReservationResponseDTO.builder().build()));

        mockMvc.perform(get("/api/v1/branches/{branchId}/reservations", branchId)
                        .param("date", "2026-11-25")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/reservations/{id} retorna 200 OK para titular o encargado")
    public void testGetReservationById_Success() throws Exception {
        UUID resId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.getReservationById(resId, "cust@test.com"))
                .thenReturn(ReservationResponseDTO.builder().id(resId).build());

        mockMvc.perform(get("/api/v1/reservations/{id}", resId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(resId.toString()));
    }

    @Test
    @DisplayName("GET /api/v1/reservations/{id} retorna 403 Forbidden cuando falla Anti-IDOR")
    public void testGetReservationById_Forbidden() throws Exception {
        UUID resId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("attacker@test.com");
        when(reservationServiceMock.getReservationById(resId, "attacker@test.com"))
                .thenThrow(new org.springframework.security.access.AccessDeniedException("Access denied"));

        mockMvc.perform(get("/api/v1/reservations/{id}", resId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @DisplayName("POST /api/v1/reservations retorna 409 Conflict por overbooking o branch cerrado")
    public void testCreateReservation_Conflict() throws Exception {
        ReservationRequestDTO req = ReservationRequestDTO.builder()
                .branchId(UUID.randomUUID())
                .partySize(4)
                .reservationDateTime(LocalDateTime.now().plusDays(1))
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reservationServiceMock.createReservation(any(), eq("cust@test.com")))
                .thenThrow(new com.tallerwebi.shared.exception.ConflictException("Branch does not accept reservations."));

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }
}
