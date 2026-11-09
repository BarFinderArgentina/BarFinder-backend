package com.tallerwebi.visit;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepositoryImpl;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductType;
import com.tallerwebi.shared.exception.DuplicateReviewException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.UserRepositoryImpl;
import com.tallerwebi.visit.dto.CreateMenuItemReviewDTO;
import com.tallerwebi.visit.dto.CreateReviewBatchRequestDTO;
import com.tallerwebi.visit.dto.ReviewBatchResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({
        ReviewServiceImpl.class,
        ReviewRepositoryImpl.class,
        VisitRepositoryImpl.class,
        BranchRepositoryImpl.class,
        UserRepositoryImpl.class
})
public class ReviewBatchAtomicIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ReviewRepository reviewRepository;

    private Customer customer;
    private Brand brand;
    private Branch branch;
    private Visit visit;
    private MenuItem item1;
    private MenuItem item2;
    private MenuItem item3;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .cognitoId("cognito-" + UUID.randomUUID())
                .email("cust-" + UUID.randomUUID() + "@barfinder.com")
                .fullName("Test Customer")
                .active(true)
                .build();
        entityManager.persist(customer);

        brand = Brand.builder().name("Temple Brand").build();
        entityManager.persist(brand);

        branch = Branch.builder().name("Temple Palermo").brand(brand).build();
        entityManager.persist(branch);

        visit = Visit.builder()
                .customer(customer)
                .branch(branch)
                .status(VisitStatus.ACTIVE)
                .origin(VisitOrigin.WALK_IN)
                .visitDate(LocalDateTime.now())
                .build();
        entityManager.persist(visit);

        Product prod1 = Product.builder().name("Negroni").category(ProductCategory.BEBIDA).type(ProductType.INDIVIDUAL).brand(brand).build();
        Product prod2 = Product.builder().name("Burger").category(ProductCategory.COMIDA).type(ProductType.INDIVIDUAL).brand(brand).build();
        Product prod3 = Product.builder().name("Papas").category(ProductCategory.COMIDA).type(ProductType.TO_SHARE).brand(brand).build();
        entityManager.persist(prod1);
        entityManager.persist(prod2);
        entityManager.persist(prod3);

        item1 = MenuItem.builder().branch(branch).product(prod1).price(1200.0).build();
        item2 = MenuItem.builder().branch(branch).product(prod2).price(2500.0).build();
        item3 = MenuItem.builder().branch(branch).product(prod3).price(1500.0).build();
        entityManager.persist(item1);
        entityManager.persist(item2);
        entityManager.persist(item3);

        entityManager.flush();
    }

    @Test
    @DisplayName("Batch atómico exitoso: 3 reviews válidas se guardan de forma conjunta")
    void testBatch_AllValid_PersistsAll() {
        CreateReviewBatchRequestDTO request = CreateReviewBatchRequestDTO.builder()
                .visitId(visit.getId())
                .reviews(List.of(
                        CreateMenuItemReviewDTO.builder().menuItemId(item1.getId()).rating(5).comment("Excelente Negroni").build(),
                        CreateMenuItemReviewDTO.builder().menuItemId(item2.getId()).rating(4).comment("Buena hamburguesa").build(),
                        CreateMenuItemReviewDTO.builder().menuItemId(item3.getId()).rating(3).comment("Papas regulares").build()
                ))
                .build();

        ReviewBatchResponseDTO response = reviewService.createReviewsBatch(request, customer.getEmail());

        assertNotNull(response);
        assertEquals(3, response.getCreatedCount());

        List<Review> persisted = reviewRepository.findByVisit(visit);
        assertEquals(3, persisted.size());

        // Paso 8 & 26: Cada MenuItem actualiza únicamente sus estadísticas correspondientes
        entityManager.clear();
        MenuItem mi1 = entityManager.find(MenuItem.class, item1.getId());
        MenuItem mi2 = entityManager.find(MenuItem.class, item2.getId());
        MenuItem mi3 = entityManager.find(MenuItem.class, item3.getId());

        assertEquals(5.0, mi1.getAverageRating());
        assertEquals(1L, mi1.getRatingsCount());

        assertEquals(4.0, mi2.getAverageRating());
        assertEquals(1L, mi2.getRatingsCount());

        assertEquals(3.0, mi3.getAverageRating());
        assertEquals(1L, mi3.getRatingsCount());
    }

    @Test
    @DisplayName("Atomicidad y Rollback (Paso 27): si 1 review falla, se hace rollback y las estadísticas no cambian")
    void testBatch_OneConflict_AbortsAndRollsBackAll() {
        // Pre-insertar una review para el item 2
        Review existingReview = Review.builder()
                .visit(visit)
                .menuItem(item2)
                .rating(4)
                .comment("Pre-existing review")
                .createdAt(LocalDateTime.now())
                .build();
        entityManager.persist(existingReview);
        item2.setAverageRating(4.0);
        item2.setRatingsCount(1L);
        entityManager.persist(item2);
        entityManager.flush();

        assertEquals(1, reviewRepository.findByVisit(visit).size(), "Debe existir exactamente 1 review preexistente");

        // Intentar batch donde item1 es nuevo, item2 es duplicado (conflicto 409), item3 es nuevo
        CreateReviewBatchRequestDTO request = CreateReviewBatchRequestDTO.builder()
                .visitId(visit.getId())
                .reviews(List.of(
                        CreateMenuItemReviewDTO.builder().menuItemId(item1.getId()).rating(5).comment("Negroni").build(),
                        CreateMenuItemReviewDTO.builder().menuItemId(item2.getId()).rating(2).comment("Duplicate Burger").build(),
                        CreateMenuItemReviewDTO.builder().menuItemId(item3.getId()).rating(4).comment("Papas").build()
                ))
                .build();

        assertThrows(DuplicateReviewException.class, () ->
                reviewService.createReviewsBatch(request, customer.getEmail()));

        // Paso 27: Verificar que NINGUNA review adicional fue guardada
        List<Review> persisted = reviewRepository.findByVisit(visit);
        assertEquals(1, persisted.size(), "El conteo de reviews debe seguir siendo 1");
        assertEquals(item2.getId(), persisted.get(0).getMenuItem().getId());

        // Paso 27: Verificar que las estadísticas de item1 e item3 no cambiaron (siguen null y 0)
        entityManager.clear();
        MenuItem mi1 = entityManager.find(MenuItem.class, item1.getId());
        MenuItem mi2 = entityManager.find(MenuItem.class, item2.getId());
        MenuItem mi3 = entityManager.find(MenuItem.class, item3.getId());

        assertNull(mi1.getAverageRating());
        assertEquals(0L, mi1.getRatingsCount());

        assertEquals(4.0, mi2.getAverageRating());
        assertEquals(1L, mi2.getRatingsCount());

        assertNull(mi3.getAverageRating());
        assertEquals(0L, mi3.getRatingsCount());
    }

    @Test
    @DisplayName("Paso 25: Creación individual actualiza averageRating y ratingsCount progresivamente")
    void testSingleReview_UpdatesStatsProgressively() {
        // Inicialmente item1 no tiene reviews
        assertNull(item1.getAverageRating());
        assertEquals(0L, item1.getRatingsCount());

        // Primera review: 5 estrellas
        reviewService.createReview(
                com.tallerwebi.visit.dto.CreateReviewRequestDTO.builder()
                        .visitId(visit.getId())
                        .menuItemId(item1.getId())
                        .rating(5)
                        .comment("Excelente")
                        .build(),
                customer.getEmail()
        );

        entityManager.clear();
        MenuItem miAfterFirst = entityManager.find(MenuItem.class, item1.getId());
        assertEquals(5.0, miAfterFirst.getAverageRating());
        assertEquals(1L, miAfterFirst.getRatingsCount());

        // Segunda visita del mismo o diferente usuario
        Visit visit2 = Visit.builder()
                .customer(customer)
                .branch(branch)
                .status(VisitStatus.ACTIVE)
                .origin(VisitOrigin.WALK_IN)
                .visitDate(LocalDateTime.now())
                .build();
        entityManager.persist(visit2);
        entityManager.flush();

        // Segunda review para el mismo MenuItem: 3 estrellas
        reviewService.createReview(
                com.tallerwebi.visit.dto.CreateReviewRequestDTO.builder()
                        .visitId(visit2.getId())
                        .menuItemId(item1.getId())
                        .rating(3)
                        .comment("Regular")
                        .build(),
                customer.getEmail()
        );

        entityManager.clear();
        MenuItem miAfterSecond = entityManager.find(MenuItem.class, item1.getId());
        assertEquals(4.0, miAfterSecond.getAverageRating(), "AVG(5, 3) debe ser exactamente 4.0");
        assertEquals(2L, miAfterSecond.getRatingsCount(), "ratingsCount debe ser 2");
    }

    @Test
    @DisplayName("Paso 28: Dos Visits con reviews sobre el mismo MenuItem convergen a ratingsCount=2 y averageRating=4.5")
    void testTwoVisits_SameMenuItem_ConvergeToRatingsCount2AndAverage4Point5() {
        Customer customerB = Customer.builder()
                .cognitoId("cognito-b-" + UUID.randomUUID())
                .email("cust-b-" + UUID.randomUUID() + "@barfinder.com")
                .fullName("Customer B")
                .active(true)
                .build();
        entityManager.persist(customerB);

        Visit visitB = Visit.builder()
                .customer(customerB)
                .branch(branch)
                .status(VisitStatus.ACTIVE)
                .origin(VisitOrigin.WALK_IN)
                .visitDate(LocalDateTime.now())
                .build();
        entityManager.persist(visitB);
        entityManager.flush();

        // Customer A -> Visit A -> MenuItem 1 -> rating 5
        reviewService.createReview(
                com.tallerwebi.visit.dto.CreateReviewRequestDTO.builder()
                        .visitId(visit.getId())
                        .menuItemId(item1.getId())
                        .rating(5)
                        .build(),
                customer.getEmail()
        );

        // Customer B -> Visit B -> MenuItem 1 -> rating 4
        reviewService.createReview(
                com.tallerwebi.visit.dto.CreateReviewRequestDTO.builder()
                        .visitId(visitB.getId())
                        .menuItemId(item1.getId())
                        .rating(4)
                        .build(),
                customerB.getEmail()
        );

        // Verificar consistencia final: ratingsCount = 2, averageRating = 4.5
        entityManager.clear();
        MenuItem finalItem = entityManager.find(MenuItem.class, item1.getId());
        assertEquals(2L, finalItem.getRatingsCount(), "ratingsCount final debe ser exactamente 2");
        assertEquals(4.5, finalItem.getAverageRating(), "averageRating final debe ser exactamente 4.5");
    }
}
