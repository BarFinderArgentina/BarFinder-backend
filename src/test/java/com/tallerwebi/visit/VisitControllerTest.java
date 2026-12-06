package com.tallerwebi.visit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tallerwebi.shared.exception.GlobalExceptionHandler;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.VisitRequestDTO;
import com.tallerwebi.visit.dto.VisitResponseDTO;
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
public class VisitControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VisitService visitServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private VisitController visitController;

    private ObjectMapper objectMapper;
    private boolean provideAuth = true;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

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

        mockMvc = MockMvcBuilders.standaloneSetup(visitController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/visits guarda y retorna 201 CREATED")
    public void testRecordVisit() throws Exception {
        UUID branchId = UUID.randomUUID();
        VisitRequestDTO req = VisitRequestDTO.builder()
                .branchId(branchId)
                .origin(VisitOrigin.WALK_IN)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.recordVisit(any(), eq("cust@test.com"))).thenReturn(VisitResponseDTO.builder().id(UUID.randomUUID()).build());

        mockMvc.perform(post("/api/v1/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /api/v1/visits retorna lista de visitas del usuario")
    public void testGetVisits() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.getCustomerVisits("cust@test.com")).thenReturn(List.of(VisitResponseDTO.builder().build()));

        mockMvc.perform(get("/api/v1/visits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/visits/active con visita activa retorna 200 OK y DTO")
    public void testGetActiveVisit_Found() throws Exception {
        UUID visitId = UUID.randomUUID();
        QrCheckInResponseDTO dto = QrCheckInResponseDTO.builder()
                .visitId(visitId)
                .branchName("Bar Palermo")
                .status(VisitStatus.ACTIVE)
                .origin(VisitOrigin.WALK_IN)
                .alreadyCheckedIn(true)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.getActiveVisit("cust@test.com", null)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/visits/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitId").value(visitId.toString()))
                .andExpect(jsonPath("$.branchName").value("Bar Palermo"))
                .andExpect(jsonPath("$.alreadyCheckedIn").value(true));
    }

    @Test
    @DisplayName("GET /api/v1/visits/active sin visita activa retorna 204 No Content")
    public void testGetActiveVisit_NotFound_Returns204NoContent() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.getActiveVisit("cust@test.com", null)).thenReturn(null);

        mockMvc.perform(get("/api/v1/visits/active"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("PATCH /api/v1/visits/{id}/complete completa la visita y retorna 200 OK")
    public void testCompleteVisit_Success() throws Exception {
        UUID visitId = UUID.randomUUID();
        QrCheckInResponseDTO dto = QrCheckInResponseDTO.builder()
                .visitId(visitId)
                .status(VisitStatus.COMPLETED)
                .origin(VisitOrigin.WALK_IN)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.completeVisit(visitId, "cust@test.com")).thenReturn(dto);

        mockMvc.perform(patch("/api/v1/visits/{id}/complete", visitId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("PATCH /api/v1/visits/{id}/complete sin JWT retorna 401 Unauthorized")
    public void testCompleteVisit_Unauthenticated_Returns401() throws Exception {
        provideAuth = false;
        UUID visitId = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/visits/{id}/complete", visitId))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }
}
