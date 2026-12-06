package com.tallerwebi.visit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tallerwebi.shared.exception.DuplicateReviewException;
import com.tallerwebi.shared.exception.GlobalExceptionHandler;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.visit.dto.CreateReviewRequestDTO;
import com.tallerwebi.visit.dto.ReviewResponseDTO;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class ReviewControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReviewService reviewServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private ReviewController reviewController;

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

        mockMvc = MockMvcBuilders.standaloneSetup(reviewController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/reviews con payload válido retorna 201 CREATED y ReviewResponseDTO")
    public void testCreateReview_Valid_Returns201Created() throws Exception {
        UUID visitId = UUID.randomUUID();
        UUID menuItemId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();

        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .comment("Excelente")
                .photoUrl("https://example.com/photo.jpg")
                .build();

        ReviewResponseDTO responseDTO = ReviewResponseDTO.builder()
                .id(reviewId)
                .visitId(visitId)
                .menuItemId(menuItemId)
                .menuItemName("Negroni")
                .branchId(UUID.randomUUID())
                .branchName("Bar Palermo")
                .rating(5)
                .comment("Excelente")
                .photoUrl("https://example.com/photo.jpg")
                .createdAt(LocalDateTime.now())
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reviewServiceMock.createReview(any(CreateReviewRequestDTO.class), eq("cust@test.com")))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(reviewId.toString()))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.menuItemName").value("Negroni"))
                .andExpect(jsonPath("$.comment").value("Excelente"));
    }

    @Test
    @DisplayName("POST /api/v1/reviews con rating inválido (>5) retorna 400 Bad Request")
    public void testCreateReview_InvalidRating_Returns400BadRequest() throws Exception {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(UUID.randomUUID())
                .menuItemId(UUID.randomUUID())
                .rating(6)
                .build();

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/reviews con rating inválido (<1) retorna 400 Bad Request")
    public void testCreateReview_RatingZero_Returns400BadRequest() throws Exception {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(UUID.randomUUID())
                .menuItemId(UUID.randomUUID())
                .rating(0)
                .build();

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/reviews con rating null retorna 400 Bad Request")
    public void testCreateReview_RatingNull_Returns400BadRequest() throws Exception {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(UUID.randomUUID())
                .menuItemId(UUID.randomUUID())
                .rating(null)
                .build();

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/reviews duplicado retorna 409 Conflict")
    public void testCreateReview_DuplicateReview_Returns409Conflict() throws Exception {
        UUID visitId = UUID.randomUUID();
        UUID menuItemId = UUID.randomUUID();

        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reviewServiceMock.createReview(any(CreateReviewRequestDTO.class), eq("cust@test.com")))
                .thenThrow(new DuplicateReviewException("Ya existe una calificación para este producto en la visita seleccionada."));

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Ya existe una calificación para este producto en la visita seleccionada."));
    }

    @Test
    @DisplayName("POST /api/v1/reviews con visit perteneciente a otro Customer retorna 403 Forbidden")
    public void testCreateReview_UnauthorizedVisit_Returns403Forbidden() throws Exception {
        UUID visitId = UUID.randomUUID();
        UUID menuItemId = UUID.randomUUID();

        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reviewServiceMock.createReview(any(CreateReviewRequestDTO.class), eq("cust@test.com")))
                .thenThrow(new UnauthorizedVisitException("No puedes calificar una visita que no te pertenece."));

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("No puedes calificar una visita que no te pertenece."));
    }

    @Test
    @DisplayName("POST /api/v1/reviews con entidad no encontrada retorna 404 Not Found")
    public void testCreateReview_NotFound_Returns404NotFound() throws Exception {
        UUID visitId = UUID.randomUUID();
        UUID menuItemId = UUID.randomUUID();

        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reviewServiceMock.createReview(any(CreateReviewRequestDTO.class), eq("cust@test.com")))
                .thenThrow(new ResourceNotFoundException("Visita no encontrada con ID: " + visitId));

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("POST /api/v1/reviews sin JWT autenticado retorna 401 Unauthorized")
    public void testCreateReview_Unauthenticated_Returns401Unauthorized() throws Exception {
        provideAuth = false;

        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(UUID.randomUUID())
                .menuItemId(UUID.randomUUID())
                .rating(5)
                .build();

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Usuario no autenticado o token inválido"));
    }

    @Test
    @DisplayName("GET /api/v1/reviews/visit/{visitId} con usuario autenticado retorna 200 OK y lista de ReviewResponseDTO")
    public void testGetReviewsByVisit_Success() throws Exception {
        UUID visitId = UUID.randomUUID();
        ReviewResponseDTO dto = ReviewResponseDTO.builder()
                .id(UUID.randomUUID())
                .visitId(visitId)
                .menuItemId(UUID.randomUUID())
                .rating(5)
                .build();

        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reviewServiceMock.getVisitReviews(visitId, "cust@test.com")).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/reviews/visit/{visitId}", visitId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/reviews/visit/{visitId} sin autenticación retorna 401 Unauthorized")
    public void testGetReviewsByVisit_Unauthenticated_Returns401() throws Exception {
        provideAuth = false;
        UUID visitId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/reviews/visit/{visitId}", visitId))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    @DisplayName("GET /api/v1/reviews/visit/{visitId} sobre visita ajena retorna 403 Forbidden")
    public void testGetReviewsByVisit_OtherCustomer_Returns403() throws Exception {
        UUID visitId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reviewServiceMock.getVisitReviews(visitId, "cust@test.com"))
                .thenThrow(new UnauthorizedVisitException("The visit does not belong to the authenticated customer."));

        mockMvc.perform(get("/api/v1/reviews/visit/{visitId}", visitId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @DisplayName("GET /api/v1/reviews/visit/{visitId} con visita inexistente retorna 404 Not Found")
    public void testGetReviewsByVisit_NotFound_Returns404() throws Exception {
        UUID visitId = UUID.randomUUID();
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        when(reviewServiceMock.getVisitReviews(visitId, "cust@test.com"))
                .thenThrow(new ResourceNotFoundException("Visit not found with ID: " + visitId));

        mockMvc.perform(get("/api/v1/reviews/visit/{visitId}", visitId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TESTS DE POST /api/v1/reviews/batch
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/v1/reviews/batch con datos válidos retorna 201 Created y ReviewBatchResponseDTO")
    public void testCreateReviewsBatch_Success() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        UUID visitId = UUID.randomUUID();
        UUID item1Id = UUID.randomUUID();
        UUID item2Id = UUID.randomUUID();

        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(item1Id).rating(5).comment("Excelente").build(),
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(item2Id).rating(4).comment("Muy bueno").build()
                ))
                .build();

        com.tallerwebi.visit.dto.ReviewBatchResponseDTO responseDTO = com.tallerwebi.visit.dto.ReviewBatchResponseDTO.builder()
                .visitId(visitId)
                .createdCount(2)
                .reviews(List.of(
                        ReviewResponseDTO.builder().id(UUID.randomUUID()).visitId(visitId).menuItemId(item1Id).rating(5).comment("Excelente").build(),
                        ReviewResponseDTO.builder().id(UUID.randomUUID()).visitId(visitId).menuItemId(item2Id).rating(4).comment("Muy bueno").build()
                ))
                .build();

        when(reviewServiceMock.createReviewsBatch(eq(request), eq("cust@test.com"))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/reviews/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visitId").value(visitId.toString()))
                .andExpect(jsonPath("$.createdCount").value(2))
                .andExpect(jsonPath("$.reviews.length()").value(2))
                .andExpect(jsonPath("$.reviews[0].comment").value("Excelente"))
                .andExpect(jsonPath("$.reviews[1].comment").value("Muy bueno"));
    }

    @Test
    @DisplayName("POST /api/v1/reviews/batch sin autenticación retorna 401 Unauthorized")
    public void testCreateReviewsBatch_Unauthenticated() throws Exception {
        provideAuth = false;
        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(UUID.randomUUID())
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(UUID.randomUUID()).rating(5).build()
                ))
                .build();

        mockMvc.perform(post("/api/v1/reviews/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    @DisplayName("POST /api/v1/reviews/batch con lista vacía retorna 400 Bad Request")
    public void testCreateReviewsBatch_EmptyReviews_Returns400() throws Exception {
        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(UUID.randomUUID())
                .reviews(List.of())
                .build();

        mockMvc.perform(post("/api/v1/reviews/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/reviews/batch cuando el servicio lanza DuplicateReviewException retorna 409 Conflict")
    public void testCreateReviewsBatch_Conflict_Returns409() throws Exception {
        when(jwtMock.getClaimAsString("email")).thenReturn("cust@test.com");
        UUID visitId = UUID.randomUUID();
        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(UUID.randomUUID()).rating(5).build()
                ))
                .build();

        when(reviewServiceMock.createReviewsBatch(eq(request), eq("cust@test.com")))
                .thenThrow(new DuplicateReviewException("A review already exists"));

        mockMvc.perform(post("/api/v1/reviews/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }
}
