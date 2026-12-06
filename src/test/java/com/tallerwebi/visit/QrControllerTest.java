package com.tallerwebi.visit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tallerwebi.shared.exception.GlobalExceptionHandler;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.ScanQrRequestDTO;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class QrControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VisitService visitServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private QrController qrController;

    private ObjectMapper objectMapper;
    private boolean provideAuth = true;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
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

        mockMvc = MockMvcBuilders.standaloneSetup(qrController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/qr/scan exitoso retorna 200 OK y QrCheckInResponseDTO")
    public void testScanQr_Success_Returns200OK() throws Exception {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");
        UUID visitId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        QrCheckInResponseDTO responseDTO = QrCheckInResponseDTO.builder()
                .visitId(visitId)
                .branchId(branchId)
                .branchName("Bar Palermo")
                .origin(VisitOrigin.WALK_IN)
                .status(VisitStatus.ACTIVE)
                .visitDate(LocalDateTime.now())
                .alreadyCheckedIn(false)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.checkInWithQr(any(ScanQrRequestDTO.class), eq("cust@test.com")))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/qr/scan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitId").value(visitId.toString()))
                .andExpect(jsonPath("$.branchName").value("Bar Palermo"))
                .andExpect(jsonPath("$.origin").value("WALK_IN"))
                .andExpect(jsonPath("$.alreadyCheckedIn").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/qr/scan repetido retorna 200 OK con alreadyCheckedIn = true")
    public void testScanQr_RepeatedScan_Returns200WithAlreadyCheckedInTrue() throws Exception {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");
        UUID visitId = UUID.randomUUID();

        QrCheckInResponseDTO responseDTO = QrCheckInResponseDTO.builder()
                .visitId(visitId)
                .branchId(UUID.randomUUID())
                .branchName("Bar Palermo")
                .origin(VisitOrigin.WALK_IN)
                .status(VisitStatus.ACTIVE)
                .visitDate(LocalDateTime.now())
                .alreadyCheckedIn(true)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.checkInWithQr(any(ScanQrRequestDTO.class), eq("cust@test.com")))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/qr/scan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alreadyCheckedIn").value(true));
    }

    @Test
    @DisplayName("POST /api/v1/qr/scan sin JWT retorna 401 Unauthorized")
    public void testScanQr_Unauthenticated_Returns401() throws Exception {
        provideAuth = false;
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");

        mockMvc.perform(post("/api/v1/qr/scan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    @DisplayName("POST /api/v1/qr/scan usuario no Customer retorna 403 Forbidden")
    public void testScanQr_NonCustomer_Returns403() throws Exception {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-PALERMO-123");

        when(jwtMock.getClaimAsString("email")).thenReturn("owner@test.com");
        when(visitServiceMock.checkInWithQr(any(ScanQrRequestDTO.class), eq("owner@test.com")))
                .thenThrow(new UnauthorizedVisitException("Solo clientes pueden realizar check-in"));

        mockMvc.perform(post("/api/v1/qr/scan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @DisplayName("POST /api/v1/qr/scan con QR inexistente retorna 404 Not Found")
    public void testScanQr_InvalidQr_Returns404() throws Exception {
        ScanQrRequestDTO request = new ScanQrRequestDTO("QR-UNKNOWN");

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(visitServiceMock.checkInWithQr(any(ScanQrRequestDTO.class), eq("cust@test.com")))
                .thenThrow(new ResourceNotFoundException("No se encontró sucursal con el QR provisto"));

        mockMvc.perform(post("/api/v1/qr/scan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("POST /api/v1/qr/scan con payload en blanco retorna 400 Bad Request")
    public void testScanQr_BlankQr_Returns400() throws Exception {
        ScanQrRequestDTO request = new ScanQrRequestDTO("");

        mockMvc.perform(post("/api/v1/qr/scan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
