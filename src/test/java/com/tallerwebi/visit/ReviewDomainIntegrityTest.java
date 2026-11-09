package com.tallerwebi.visit;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.product.Product;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductType;
import com.tallerwebi.user.Customer;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ReviewDomainIntegrityTest {

    @Autowired
    private TestEntityManager entityManager;

    private Customer customer;
    private Brand brand;
    private Branch branch;
    private Product product;
    private Visit visit;
    private MenuItem menuItem;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .cognitoId("cognito-" + UUID.randomUUID())
                .email("test-" + UUID.randomUUID() + "@barfinder.com")
                .fullName("Test Customer")
                .active(true)
                .build();
        entityManager.persist(customer);

        brand = Brand.builder()
                .name("Brand Test")
                .build();
        entityManager.persist(brand);

        branch = Branch.builder()
                .name("Branch Test")
                .brand(brand)
                .build();
        entityManager.persist(branch);

        product = Product.builder()
                .name("Negroni Classic")
                .category(ProductCategory.DRINK)
                .type(ProductType.INDIVIDUAL)
                .build();
        entityManager.persist(product);

        menuItem = MenuItem.builder()
                .branch(branch)
                .product(product)
                .price(1500.0)
                .available(true)
                .active(true)
                .build();
        entityManager.persist(menuItem);

        visit = Visit.builder()
                .customer(customer)
                .branch(branch)
                .origin(VisitOrigin.WALK_IN)
                .status(VisitStatus.ACTIVE)
                .visitDate(LocalDateTime.now())
                .build();
        entityManager.persist(visit);

        entityManager.flush();
    }

    @Test
    @DisplayName("Persistir Review válida con visit, menuItem y rating 1..5 es exitoso y asigna createdAt")
    void testSaveValidReview_Success() {
        Review review = Review.builder()
                .visit(visit)
                .menuItem(menuItem)
                .rating(5)
                .comment("Excelente trago")
                .build();

        Review persisted = entityManager.persistAndFlush(review);

        assertNotNull(persisted.getId());
        assertNotNull(persisted.getCreatedAt(), "createdAt debe ser asignado automáticamente");
        assertEquals(5, persisted.getRating());
        assertEquals(visit.getId(), persisted.getVisit().getId());
        assertEquals(menuItem.getId(), persisted.getMenuItem().getId());
    }

    @Test
    @DisplayName("DB Constraint: UNIQUE(visit_id, menu_item_id) impide dos reviews del mismo MenuItem en la misma Visit")
    void testUniqueConstraint_VisitAndMenuItem_ThrowsException() {
        Review review1 = Review.builder()
                .visit(visit)
                .menuItem(menuItem)
                .rating(5)
                .comment("Primera review")
                .build();
        entityManager.persistAndFlush(review1);

        Review review2 = Review.builder()
                .visit(visit)
                .menuItem(menuItem)
                .rating(3)
                .comment("Segunda review duplicada")
                .build();

        entityManager.persist(review2);
        assertThrows(PersistenceException.class, () -> entityManager.flush());
    }

    @Test
    @DisplayName("DB Constraint: UNIQUE(menu_section_id, product_id) en MenuItem impide dos items del mismo producto en la misma sección")
    void testUniqueConstraint_BranchAndProduct_ThrowsException() {
        MenuItem duplicateMenuItem = MenuItem.builder()
                .menuSection(menuItem.getMenuSection())
                .product(product)
                .price(1800.0)
                .available(true)
                .active(true)
                .build();

        entityManager.persist(duplicateMenuItem);
        assertThrows(PersistenceException.class, () -> entityManager.flush());
    }

    @Test
    @DisplayName("Bean Validation / Constraint: rating < 1 (rating=0) es rechazado")
    void testRatingConstraint_BelowMin_ThrowsException() {
        Review invalidReview = Review.builder()
                .visit(visit)
                .menuItem(menuItem)
                .rating(0)
                .build();

        entityManager.persist(invalidReview);
        assertThrows(ConstraintViolationException.class, () -> entityManager.flush());
    }

    @Test
    @DisplayName("Bean Validation / Constraint: rating > 5 (rating=6) es rechazado")
    void testRatingConstraint_AboveMax_ThrowsException() {
        Review invalidReview = Review.builder()
                .visit(visit)
                .menuItem(menuItem)
                .rating(6)
                .build();

        entityManager.persist(invalidReview);
        assertThrows(ConstraintViolationException.class, () -> entityManager.flush());
    }

    @Test
    @DisplayName("Bean Validation / Constraint: rating null es rechazado")
    void testRatingConstraint_Null_ThrowsException() {
        Review invalidReview = Review.builder()
                .visit(visit)
                .menuItem(menuItem)
                .rating(null)
                .build();

        entityManager.persist(invalidReview);
        assertThrows(ConstraintViolationException.class, () -> entityManager.flush());
    }

    @Test
    @DisplayName("Bean Validation / Constraint: visit null es rechazado")
    void testVisitConstraint_Null_ThrowsException() {
        Review invalidReview = Review.builder()
                .visit(null)
                .menuItem(menuItem)
                .rating(4)
                .build();

        entityManager.persist(invalidReview);
        assertThrows(ConstraintViolationException.class, () -> entityManager.flush());
    }

    @Test
    @DisplayName("Bean Validation / Constraint: menuItem null es rechazado")
    void testMenuItemConstraint_Null_ThrowsException() {
        Review invalidReview = Review.builder()
                .visit(visit)
                .menuItem(null)
                .rating(4)
                .build();

        entityManager.persist(invalidReview);
        assertThrows(ConstraintViolationException.class, () -> entityManager.flush());
    }
}
