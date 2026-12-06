package com.tallerwebi.visit;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.product.Product;
import com.tallerwebi.shared.exception.BranchMismatchException;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.DuplicateReviewException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UnauthorizedVisitException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.visit.dto.CreateReviewRequestDTO;
import com.tallerwebi.visit.dto.ReviewResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepositoryMock;

    @Mock
    private VisitRepository visitRepositoryMock;

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private BranchRepository branchRepositoryMock;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Customer customer;
    private Branch branch;
    private Visit visit;
    private Product product;
    private MenuItem menuItem;
    private UUID visitId;
    private UUID menuItemId;
    private UUID branchId;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        customer = Customer.builder()
                .id(customerId)
                .email("cust@test.com")
                .fullName("Test Customer")
                .build();

        branchId = UUID.randomUUID();
        branch = Branch.builder()
                .id(branchId)
                .name("Bar Palermo")
                .build();

        visitId = UUID.randomUUID();
        visit = Visit.builder()
                .id(visitId)
                .customer(customer)
                .branch(branch)
                .status(VisitStatus.ACTIVE)
                .build();

        product = Product.builder()
                .id(UUID.randomUUID())
                .name("Negroni")
                .build();

        menuItemId = UUID.randomUUID();
        menuItem = MenuItem.builder()
                .id(menuItemId)
                .branch(branch)
                .product(product)
                .price(1200.0)
                .ratingsCount(0L)
                .build();

        lenient().when(branchRepositoryMock.findMenuItemByIdWithLock(any(UUID.class)))
                .thenAnswer(inv -> branchRepositoryMock.findMenuItemById(inv.getArgument(0)));
        lenient().when(reviewRepositoryMock.getRatingAggregateByMenuItem(any(UUID.class)))
                .thenReturn(new com.tallerwebi.visit.dto.MenuItemRatingAggregate(5.0, 1L));
        lenient().when(reviewRepositoryMock.getGlobalAverageRating())
                .thenReturn(4.5);
    }

    @Test
    @DisplayName("Creación válida: Customer correcto, Visit correcta, MenuItem del mismo Branch y rating válido crea Review")
    void testCreateReviewSuccess() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .comment("Excelente")
                .photoUrl("https://example.com/photo.jpg")
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, menuItemId)).thenReturn(false);

        Review savedReview = Review.builder()
                .id(UUID.randomUUID())
                .visit(visit)
                .menuItem(menuItem)
                .rating(5)
                .comment("Excelente")
                .photoUrl("https://example.com/photo.jpg")
                .createdAt(LocalDateTime.now())
                .build();
        when(reviewRepositoryMock.save(any(Review.class))).thenReturn(savedReview);

        ReviewResponseDTO response = reviewService.createReview(request, "cust@test.com");

        assertNotNull(response);
        assertEquals(savedReview.getId(), response.getId());
        assertEquals(visitId, response.getVisitId());
        assertEquals(menuItemId, response.getMenuItemId());
        assertEquals("Negroni", response.getMenuItemName());
        assertEquals(branchId, response.getBranchId());
        assertEquals("Bar Palermo", response.getBranchName());
        assertEquals(5, response.getRating());
        assertEquals("Excelente", response.getComment());
        verify(reviewRepositoryMock).save(any(Review.class));
    }

    @Test
    @DisplayName("Rating inválido 0 debe ser rechazado")
    void testCreateReviewInvalidRatingZero() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(0)
                .build();

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verifyNoInteractions(reviewRepositoryMock);
    }

    @Test
    @DisplayName("Rating inválido 6 debe ser rechazado")
    void testCreateReviewInvalidRatingSix() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(6)
                .build();

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verifyNoInteractions(reviewRepositoryMock);
    }

    @Test
    @DisplayName("Rating null debe ser rechazado")
    void testCreateReviewInvalidRatingNull() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(null)
                .build();

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verifyNoInteractions(reviewRepositoryMock);
    }

    @Test
    @DisplayName("Email no provisto debe lanzar UnauthenticatedException")
    void testCreateReviewUnauthenticatedEmail() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        assertThrows(com.tallerwebi.shared.exception.UnauthenticatedException.class, () -> reviewService.createReview(request, null));
        assertThrows(com.tallerwebi.shared.exception.UnauthenticatedException.class, () -> reviewService.createReview(request, "  "));
    }

    @Test
    @DisplayName("Customer no encontrado debe lanzar ResourceNotFoundException")
    void testCreateReviewCustomerNotFound() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verify(visitRepositoryMock, never()).findById(any());
    }

    @Test
    @DisplayName("Visit inexistente debe lanzar ResourceNotFoundException")
    void testCreateReviewVisitNotFound() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verify(branchRepositoryMock, never()).findMenuItemById(any());
    }

    @Test
    @DisplayName("Visit perteneciente a otro Customer debe lanzar UnauthorizedVisitException")
    void testCreateReviewUnauthorizedVisit() {
        Customer anotherCustomer = Customer.builder()
                .id(UUID.randomUUID())
                .email("other@test.com")
                .build();
        Visit foreignVisit = Visit.builder()
                .id(visitId)
                .customer(anotherCustomer)
                .branch(branch)
                .build();

        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(foreignVisit);

        assertThrows(UnauthorizedVisitException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verify(branchRepositoryMock, never()).findMenuItemById(any());
    }

    @Test
    @DisplayName("MenuItem inexistente debe lanzar ResourceNotFoundException")
    void testCreateReviewMenuItemNotFound() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("MenuItem perteneciente a otro Branch debe lanzar BranchMismatchException")
    void testCreateReviewBranchMismatch() {
        Branch otherBranch = Branch.builder()
                .id(UUID.randomUUID())
                .name("Bar Recoleta")
                .build();

        MenuItem otherBranchMenuItem = MenuItem.builder()
                .id(menuItemId)
                .branch(otherBranch)
                .product(product)
                .build();

        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(otherBranchMenuItem);

        assertThrows(BranchMismatchException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Review duplicada en la misma Visit y MenuItem debe lanzar DuplicateReviewException")
    void testCreateReviewDuplicateReview() {
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, menuItemId)).thenReturn(true);

        assertThrows(DuplicateReviewException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Mismo MenuItem calificado en visitas diferentes es válido")
    void testCreateReviewDifferentVisitsSameMenuItemAllowed() {
        UUID secondVisitId = UUID.randomUUID();
        Visit secondVisit = Visit.builder()
                .id(secondVisitId)
                .customer(customer)
                .branch(branch)
                .status(VisitStatus.ACTIVE)
                .build();

        CreateReviewRequestDTO request1 = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        CreateReviewRequestDTO request2 = CreateReviewRequestDTO.builder()
                .visitId(secondVisitId)
                .menuItemId(menuItemId)
                .rating(4)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(visitRepositoryMock.findById(secondVisitId)).thenReturn(secondVisit);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(menuItem);

        // First visit has no review yet
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, menuItemId)).thenReturn(false);
        // Second visit also has no review yet
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(secondVisitId, menuItemId)).thenReturn(false);

        Review savedReview1 = Review.builder().id(UUID.randomUUID()).visit(visit).menuItem(menuItem).rating(5).build();
        Review savedReview2 = Review.builder().id(UUID.randomUUID()).visit(secondVisit).menuItem(menuItem).rating(4).build();

        when(reviewRepositoryMock.save(any(Review.class))).thenReturn(savedReview1, savedReview2);

        ReviewResponseDTO res1 = reviewService.createReview(request1, "cust@test.com");
        ReviewResponseDTO res2 = reviewService.createReview(request2, "cust@test.com");

        assertNotNull(res1);
        assertNotNull(res2);
        assertEquals(5, res1.getRating());
        assertEquals(4, res2.getRating());
        verify(reviewRepositoryMock, times(2)).save(any(Review.class));
    }

    @Test
    @DisplayName("getVisitReviews retorna lista de ReviewResponseDTO")
    void testGetVisitReviewsSuccess() {
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        Review r = Review.builder()
                .id(UUID.randomUUID())
                .visit(visit)
                .menuItem(menuItem)
                .rating(4)
                .comment("Rico")
                .build();
        when(reviewRepositoryMock.findByVisit(visit)).thenReturn(List.of(r));

        List<ReviewResponseDTO> list = reviewService.getVisitReviews(visitId);
        assertEquals(1, list.size());
        assertEquals(r.getId(), list.get(0).getId());
        assertEquals("Negroni", list.get(0).getMenuItemName());
    }

    @Test
    @DisplayName("getVisitReviews con Visit inexistente lanza ResourceNotFoundException (404)")
    void testGetVisitReviews_VisitNotFound_ThrowsResourceNotFoundException() {
        when(visitRepositoryMock.findById(visitId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.getVisitReviews(visitId));
    }

    @Test
    @DisplayName("getVisitReviews autenticado: Customer dueño de la Visit obtiene las reviews correctamente")
    void testGetVisitReviewsWithAuth_Success() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        Review r = Review.builder()
                .id(UUID.randomUUID())
                .visit(visit)
                .menuItem(menuItem)
                .rating(5)
                .comment("Excelente")
                .build();
        when(reviewRepositoryMock.findByVisit(visit)).thenReturn(List.of(r));

        List<ReviewResponseDTO> list = reviewService.getVisitReviews(visitId, "cust@test.com");
        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals(r.getId(), list.get(0).getId());
    }

    @Test
    @DisplayName("getVisitReviews autenticado: Visit de otro Customer lanza UnauthorizedVisitException (403)")
    void testGetVisitReviewsWithAuth_ForeignCustomer_ThrowsUnauthorizedVisitException() {
        Customer foreignCustomer = Customer.builder()
                .id(UUID.randomUUID())
                .email("other@test.com")
                .build();
        when(userRepositoryMock.findByEmail("other@test.com")).thenReturn(foreignCustomer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit); // visit belongs to 'customer', not 'foreignCustomer'

        assertThrows(UnauthorizedVisitException.class, () -> reviewService.getVisitReviews(visitId, "other@test.com"));
        verify(reviewRepositoryMock, never()).findByVisit(any());
    }

    @Test
    @DisplayName("getVisitReviews autenticado: Visit inexistente lanza ResourceNotFoundException (404)")
    void testGetVisitReviewsWithAuth_VisitNotFound_ThrowsResourceNotFoundException() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.getVisitReviews(visitId, "cust@test.com"));
        verify(reviewRepositoryMock, never()).findByVisit(any());
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TESTS DE FASE 3: ESTADOS DE VISIT Y BATCH DE REVIEWS
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Crear review sobre Visit COMPLETED es permitido")
    void testCreateReview_VisitCompleted_Success() {
        visit.setStatus(VisitStatus.COMPLETED);
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(4)
                .comment("Muy bueno")
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, menuItemId)).thenReturn(false);

        Review savedReview = Review.builder().id(UUID.randomUUID()).visit(visit).menuItem(menuItem).rating(4).build();
        when(reviewRepositoryMock.save(any(Review.class))).thenReturn(savedReview);

        ReviewResponseDTO res = reviewService.createReview(request, "cust@test.com");
        assertNotNull(res);
        assertEquals(4, res.getRating());
    }

    @Test
    @DisplayName("Crear review sobre Visit PENDING es rechazado con ConflictException (409)")
    void testCreateReview_VisitPending_ThrowsConflictException() {
        visit.setStatus(VisitStatus.PENDING);
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        assertThrows(ConflictException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Crear review sobre Visit CANCELLED es rechazado con ConflictException (409)")
    void testCreateReview_VisitCancelled_ThrowsConflictException() {
        visit.setStatus(VisitStatus.CANCELLED);
        CreateReviewRequestDTO request = CreateReviewRequestDTO.builder()
                .visitId(visitId)
                .menuItemId(menuItemId)
                .rating(5)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        assertThrows(ConflictException.class, () -> reviewService.createReview(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Batch sobre Visit PENDING o CANCELLED es rechazado con ConflictException (409)")
    void testCreateReviewsBatch_VisitPendingOrCancelled_ThrowsConflictException() {
        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder()
                                .menuItemId(menuItemId)
                                .rating(5)
                                .build()
                ))
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        visit.setStatus(VisitStatus.PENDING);
        assertThrows(ConflictException.class, () -> reviewService.createReviewsBatch(request, "cust@test.com"));

        visit.setStatus(VisitStatus.CANCELLED);
        assertThrows(ConflictException.class, () -> reviewService.createReviewsBatch(request, "cust@test.com"));

        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Batch exitoso: 3 MenuItems válidos con comentarios independientes se persisten correctamente")
    void testCreateReviewsBatch_Success() {
        UUID item2Id = UUID.randomUUID();
        UUID item3Id = UUID.randomUUID();

        MenuItem item2 = MenuItem.builder()
                .id(item2Id)
                .branch(branch)
                .product(Product.builder().id(UUID.randomUUID()).name("Hamburguesa").build())
                .price(2500.0)
                .build();

        MenuItem item3 = MenuItem.builder()
                .id(item3Id)
                .branch(branch)
                .product(Product.builder().id(UUID.randomUUID()).name("Papas").build())
                .price(1500.0)
                .build();

        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder()
                                .menuItemId(menuItemId)
                                .rating(5)
                                .comment("Excelente Negroni")
                                .build(),
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder()
                                .menuItemId(item2Id)
                                .rating(4)
                                .comment("Buena hamburguesa")
                                .build(),
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder()
                                .menuItemId(item3Id)
                                .rating(3)
                                .comment("Papas regulares")
                                .build()
                ))
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(menuItem);
        when(branchRepositoryMock.findMenuItemById(item2Id)).thenReturn(item2);
        when(branchRepositoryMock.findMenuItemById(item3Id)).thenReturn(item3);

        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, menuItemId)).thenReturn(false);
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, item2Id)).thenReturn(false);
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, item3Id)).thenReturn(false);

        when(reviewRepositoryMock.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            r.setId(UUID.randomUUID());
            return r;
        });

        com.tallerwebi.visit.dto.ReviewBatchResponseDTO response = reviewService.createReviewsBatch(request, "cust@test.com");

        assertNotNull(response);
        assertEquals(visitId, response.getVisitId());
        assertEquals(3, response.getCreatedCount());
        assertEquals(3, response.getReviews().size());

        // Comprobar preservación de comentarios independientes
        assertEquals("Excelente Negroni", response.getReviews().get(0).getComment());
        assertEquals(5, response.getReviews().get(0).getRating());
        assertEquals("Buena hamburguesa", response.getReviews().get(1).getComment());
        assertEquals(4, response.getReviews().get(1).getRating());
        assertEquals("Papas regulares", response.getReviews().get(2).getComment());
        assertEquals(3, response.getReviews().get(2).getRating());

        verify(reviewRepositoryMock, times(3)).save(any(Review.class));
    }

    @Test
    @DisplayName("Batch: Duplicado dentro del payload lanza IllegalArgumentException (400) y no persiste nada")
    void testCreateReviewsBatch_DuplicateInPayload_ThrowsIllegalArgumentException() {
        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(menuItemId).rating(5).build(),
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(menuItemId).rating(4).build()
                ))
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReviewsBatch(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Batch: Review ya existente en base de datos lanza DuplicateReviewException (409) y no persiste nada")
    void testCreateReviewsBatch_ExistingReviewInDb_ThrowsDuplicateReviewException() {
        UUID item2Id = UUID.randomUUID();
        MenuItem item2 = MenuItem.builder().id(item2Id).branch(branch).product(product).build();

        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(menuItemId).rating(5).build(),
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(item2Id).rating(4).build()
                ))
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, menuItemId)).thenReturn(false);

        // El segundo item ya fue calificado en la base
        when(branchRepositoryMock.findMenuItemById(item2Id)).thenReturn(item2);
        when(reviewRepositoryMock.existsByVisitIdAndMenuItemId(visitId, item2Id)).thenReturn(true);

        assertThrows(DuplicateReviewException.class, () -> reviewService.createReviewsBatch(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Batch: MenuItem inexistente lanza ResourceNotFoundException (404) y no persiste nada")
    void testCreateReviewsBatch_MenuItemNotFound_ThrowsResourceNotFoundException() {
        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(menuItemId).rating(5).build()
                ))
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.createReviewsBatch(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Batch: MenuItem de otro Branch lanza BranchMismatchException (400) y no persiste nada")
    void testCreateReviewsBatch_BranchMismatch_ThrowsBranchMismatchException() {
        Branch otherBranch = Branch.builder().id(UUID.randomUUID()).build();
        MenuItem foreignItem = MenuItem.builder().id(menuItemId).branch(otherBranch).product(product).build();

        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(menuItemId).rating(5).build()
                ))
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(foreignItem);

        assertThrows(BranchMismatchException.class, () -> reviewService.createReviewsBatch(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    @Test
    @DisplayName("Batch: Visit ajena lanza UnauthorizedVisitException (403)")
    void testCreateReviewsBatch_ForeignCustomer_ThrowsUnauthorizedVisitException() {
        Customer otherCustomer = Customer.builder().id(UUID.randomUUID()).email("cust@test.com").build();
        com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO request = com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO.builder()
                .visitId(visitId)
                .reviews(List.of(
                        com.tallerwebi.visit.dto.CreateMenuItemReviewDTO.builder().menuItemId(menuItemId).rating(5).build()
                ))
                .build();
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(otherCustomer);
        when(visitRepositoryMock.findById(visitId)).thenReturn(visit);

        assertThrows(UnauthorizedVisitException.class, () -> reviewService.createReviewsBatch(request, "cust@test.com"));
        verify(reviewRepositoryMock, never()).save(any());
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TESTS DE FASE 4: ESTADÍSTICAS Y CONFIDENCE SCORE
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Paso 2 & 24: Recalcular con 0 reviews asigna averageRating = null, ratingsCount = 0 y confidenceScore = null")
    void testRecalculateMenuItemRating_ZeroReviews_SetsNullAndZero() {
        when(branchRepositoryMock.findMenuItemByIdWithLock(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.getRatingAggregateByMenuItem(menuItemId))
                .thenReturn(new com.tallerwebi.visit.dto.MenuItemRatingAggregate(null, 0L));
        when(reviewRepositoryMock.getGlobalAverageRating()).thenReturn(4.2);

        com.tallerwebi.visit.dto.MenuItemRatingStatsDTO stats = reviewService.recalculateMenuItemRating(menuItemId);

        assertNotNull(stats);
        assertEquals(menuItemId, stats.getMenuItemId());
        assertNull(stats.getAverageRating(), "averageRating debe ser null cuando no hay reviews");
        assertEquals(0L, stats.getRatingsCount());
        assertNull(stats.getConfidenceScore(), "confidenceScore debe ser null cuando ratingsCount = 0");

        assertNull(menuItem.getAverageRating());
        assertEquals(0L, menuItem.getRatingsCount());
        verify(branchRepositoryMock).updateMenuItem(menuItem);
    }

    @Test
    @DisplayName("Paso 24: Recalcular con 1 review (rating 5) asigna averageRating = 5.0 y ratingsCount = 1")
    void testRecalculateMenuItemRating_OneReview_SetsExactStats() {
        when(branchRepositoryMock.findMenuItemByIdWithLock(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.getRatingAggregateByMenuItem(menuItemId))
                .thenReturn(new com.tallerwebi.visit.dto.MenuItemRatingAggregate(5.0, 1L));
        when(reviewRepositoryMock.getGlobalAverageRating()).thenReturn(4.2);

        com.tallerwebi.visit.dto.MenuItemRatingStatsDTO stats = reviewService.recalculateMenuItemRating(menuItemId);

        assertNotNull(stats);
        assertEquals(5.0, stats.getAverageRating());
        assertEquals(1L, stats.getRatingsCount());
        assertNotNull(stats.getConfidenceScore());

        assertEquals(5.0, menuItem.getAverageRating());
        assertEquals(1L, menuItem.getRatingsCount());
        verify(branchRepositoryMock).updateMenuItem(menuItem);
    }

    @Test
    @DisplayName("Paso 24: Recalcular con varias reviews (5, 4, 3) asigna averageRating = 4.0 y ratingsCount = 3")
    void testRecalculateMenuItemRating_MultipleReviews_SetsAverage() {
        when(branchRepositoryMock.findMenuItemByIdWithLock(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.getRatingAggregateByMenuItem(menuItemId))
                .thenReturn(new com.tallerwebi.visit.dto.MenuItemRatingAggregate(4.0, 3L));
        when(reviewRepositoryMock.getGlobalAverageRating()).thenReturn(4.0);

        com.tallerwebi.visit.dto.MenuItemRatingStatsDTO stats = reviewService.recalculateMenuItemRating(menuItemId);

        assertNotNull(stats);
        assertEquals(4.0, stats.getAverageRating());
        assertEquals(3L, stats.getRatingsCount());

        assertEquals(4.0, menuItem.getAverageRating());
        assertEquals(3L, menuItem.getRatingsCount());
        verify(branchRepositoryMock).updateMenuItem(menuItem);
    }

    @Test
    @DisplayName("Paso 11 & 24: Recalcular preserva decimales con precisión adecuada sin redondeo prematuro")
    void testRecalculateMenuItemRating_DecimalPrecision() {
        Double preciseAvg = 14.0 / 3.0; // 4.666666666666667
        when(branchRepositoryMock.findMenuItemByIdWithLock(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.getRatingAggregateByMenuItem(menuItemId))
                .thenReturn(new com.tallerwebi.visit.dto.MenuItemRatingAggregate(preciseAvg, 3L));
        when(reviewRepositoryMock.getGlobalAverageRating()).thenReturn(4.2);

        com.tallerwebi.visit.dto.MenuItemRatingStatsDTO stats = reviewService.recalculateMenuItemRating(menuItemId);

        assertNotNull(stats);
        assertEquals(preciseAvg, stats.getAverageRating());
        assertEquals(3L, stats.getRatingsCount());

        assertEquals(preciseAvg, menuItem.getAverageRating());
        assertEquals(3L, menuItem.getRatingsCount());
    }

    @Test
    @DisplayName("Recalcular con MenuItem inexistente lanza ResourceNotFoundException (404)")
    void testRecalculateMenuItemRating_MenuItemNotFound_ThrowsResourceNotFoundException() {
        when(branchRepositoryMock.findMenuItemByIdWithLock(menuItemId)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.recalculateMenuItemRating(menuItemId));
        verify(reviewRepositoryMock, never()).getRatingAggregateByMenuItem(any());
    }

    @Test
    @DisplayName("Recalcular con menuItemId nulo lanza IllegalArgumentException")
    void testRecalculateMenuItemRating_NullMenuItemId_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> reviewService.recalculateMenuItemRating(null));
    }

    @Test
    @DisplayName("Paso 12 & 18: getMenuItemRatingStats obtiene estadísticas y calcula score bayesiano sin persistirlo")
    void testGetMenuItemRatingStats_Success() {
        menuItem.setAverageRating(4.8);
        menuItem.setRatingsCount(20L);
        when(branchRepositoryMock.findMenuItemById(menuItemId)).thenReturn(menuItem);
        when(reviewRepositoryMock.getGlobalAverageRating()).thenReturn(4.2);

        com.tallerwebi.visit.dto.MenuItemRatingStatsDTO stats = reviewService.getMenuItemRatingStats(menuItemId);

        assertNotNull(stats);
        assertEquals(menuItemId, stats.getMenuItemId());
        assertEquals(4.8, stats.getAverageRating());
        assertEquals(20L, stats.getRatingsCount());

        Double expectedConfidence = ConfidenceScoreCalculator.calculate(4.8, 20L, 4.2, 15L);
        assertEquals(expectedConfidence, stats.getConfidenceScore());
        verify(branchRepositoryMock, never()).updateMenuItem(any());
    }
}

