package com.tallerwebi.integration;

import com.tallerwebi.branch.*;
import com.tallerwebi.branch.dto.CreateMenuItemRequestDTO;
import com.tallerwebi.branch.dto.CreateMenuRequestDTO;
import com.tallerwebi.branch.dto.CreateMenuSectionRequestDTO;
import com.tallerwebi.branch.dto.MenuDTO;
import com.tallerwebi.branch.dto.MenuItemDTO;
import com.tallerwebi.branch.dto.MenuSectionDTO;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepositoryImpl;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductRepositoryImpl;
import com.tallerwebi.product.ProductService;
import com.tallerwebi.product.ProductServiceImpl;
import com.tallerwebi.product.ProductType;
import com.tallerwebi.reservation.*;
import com.tallerwebi.reservation.dto.ReservationRequestDTO;
import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.search.SearchRepositoryImpl;
import com.tallerwebi.search.SearchService;
import com.tallerwebi.search.SearchServiceImpl;
import com.tallerwebi.search.dto.SearchRequestDTO;
import com.tallerwebi.search.dto.SearchResponseDTO;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepositoryImpl;
import com.tallerwebi.visit.*;
import com.tallerwebi.visit.dto.ScanQrRequestDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({
        ReservationServiceImpl.class,
        ReservationRepositoryImpl.class,
        BranchServiceImpl.class,
        BranchRepositoryImpl.class,
        ProductServiceImpl.class,
        ProductRepositoryImpl.class,
        BrandRepositoryImpl.class,
        MenuServiceImpl.class,
        MenuRepositoryImpl.class,
        UserRepositoryImpl.class,
        SearchServiceImpl.class,
        SearchRepositoryImpl.class,
        VisitServiceImpl.class,
        VisitRepositoryImpl.class,
        ReviewRepositoryImpl.class
})
public class Step3BusinessRulesIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private BranchService branchService;

    @Autowired
    private ProductService productService;

    @Autowired
    private MenuService menuService;

    @Autowired
    private SearchService searchService;

    @Autowired
    private VisitService visitService;

    private Owner owner;
    private Customer customer1;
    private Customer customer2;
    private Brand brand;
    private Branch branch;

    @BeforeEach
    void setUp() {
        owner = Owner.builder()
                .cognitoId("owner-cognito-" + UUID.randomUUID())
                .email("owner@patagonia.com")
                .fullName("Patagonia Owner")
                .active(true)
                .build();
        owner = entityManager.persist(owner);

        customer1 = Customer.builder()
                .cognitoId("customer1-cognito-" + UUID.randomUUID())
                .email("customer1@test.com")
                .fullName("Juan Perez")
                .active(true)
                .build();
        customer1 = entityManager.persist(customer1);

        customer2 = Customer.builder()
                .cognitoId("customer2-cognito-" + UUID.randomUUID())
                .email("customer2@test.com")
                .fullName("Maria Gomez")
                .active(true)
                .build();
        customer2 = entityManager.persist(customer2);

        brand = Brand.builder()
                .name("Cerveceria Patagonia")
                .owner(owner)
                .build();
        brand = entityManager.persist(brand);

        BranchAddress address = new BranchAddress();
        address.setAddressText("Av. Corrientes 1234");
        address.setLocality("San Nicolas");
        address.setLatitude(-34.6037);
        address.setLongitude(-58.3816);

        branch = Branch.builder()
                .name("Patagonia Obelisco")
                .brand(brand)
                .address(address)
                .capacity(10L)
                .acceptsReservations(true)
                .reservationToleranceMinutes(15)
                .qrToken("QR-PATAGONIA-OBELISCO-101")
                .establishmentType(EstablishmentType.BAR)
                .deleted(false)
                .build();
        branch = entityManager.persist(branch);

        setSecurityContext("owner@patagonia.com", "ROLE_BAR");
        entityManager.flush();
        entityManager.clear();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void setSecurityContext(String email, String role) {
        Jwt jwt = Jwt.withTokenValue("mock-jwt-token")
                .header("alg", "none")
                .claim("sub", email)
                .claim("email", email)
                .claim("cognito:groups", List.of(role))
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    @Test
    @DisplayName("Paso 3.1: Control de cupo en reservas, ventana de 2 horas y rechazo si no acepta reservas")
    void testReservationCapacityAndOverbookingWindow() {
        LocalDateTime baseTime = LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0);

        // 1. Reserva para 6 personas a las 20:00 -> Ocupa 6/10
        ReservationRequestDTO req1 = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(6)
                .reservationDateTime(baseTime)
                .build();
        ReservationResponseDTO res1 = reservationService.createReservation(req1, customer1.getEmail());
        assertNotNull(res1.getId());
        assertEquals(ReservationStatus.PENDING, res1.getStatus());

        // 2. Intento de reserva solapada para 5 personas a las 21:00 (dentro de ventana de 2 horas)
        // 6 + 5 = 11 > 10 (capacity) -> Debe lanzar ConflictException (409)
        ReservationRequestDTO reqOverbook = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(5)
                .reservationDateTime(baseTime.plusHours(1))
                .build();
        ConflictException overbookEx = assertThrows(ConflictException.class, () ->
                reservationService.createReservation(reqOverbook, customer2.getEmail()));
        assertTrue(overbookEx.getMessage().toLowerCase().contains("capacity"));

        // 3. Reserva fuera de la ventana de 2 horas (a las 22:30, es decir +2.5 horas)
        // No se solapa -> Debe tener éxito
        ReservationRequestDTO reqOutsideWindow = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(5)
                .reservationDateTime(baseTime.plusMinutes(150))
                .build();
        ReservationResponseDTO resOutside = reservationService.createReservation(reqOutsideWindow, customer2.getEmail());
        assertNotNull(resOutside.getId());
        assertEquals(ReservationStatus.PENDING, resOutside.getStatus());

        // 4. Sucursal con acceptsReservations = false -> ConflictException
        Branch branchNoRes = Branch.builder()
                .name("Patagonia Express")
                .brand(brand)
                .capacity(10L)
                .acceptsReservations(false)
                .deleted(false)
                .build();
        branchNoRes = entityManager.persist(branchNoRes);
        entityManager.flush();

        UUID noResBranchId = branchNoRes.getId();
        ReservationRequestDTO reqNoRes = ReservationRequestDTO.builder()
                .branchId(noResBranchId)
                .partySize(2)
                .reservationDateTime(baseTime)
                .build();
        ConflictException noResEx = assertThrows(ConflictException.class, () ->
                reservationService.createReservation(reqNoRes, customer1.getEmail()));
        assertTrue(noResEx.getMessage().contains("Branch does not accept reservations"));
    }

    @Test
    @DisplayName("Paso 3.2: Baja lógica de Branch bloqueada por reserva futura, y tras cancelar oculta de búsqueda y qr/scan preservando visitas")
    void testBranchSoftDeleteLifecycleAndCascades() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(3).withHour(21).withMinute(0);

        // 1. Crear reserva futura
        ReservationRequestDTO resReq = ReservationRequestDTO.builder()
                .branchId(branch.getId())
                .partySize(4)
                .reservationDateTime(futureTime)
                .build();
        ReservationResponseDTO res = reservationService.createReservation(resReq, customer1.getEmail());

        // 2. Crear menú, producto e ítem activo en la sucursal
        Product product = Product.builder()
                .name("Patagonia Amber Ale")
                .brand(brand)
                .category(ProductCategory.BEBIDA)
                .type(ProductType.INDIVIDUAL)
                .deleted(false)
                .build();
        product = entityManager.persist(product);

        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Carta Noche")
                .isActive(true)
                .startTime(LocalTime.of(0, 0))
                .endTime(LocalTime.of(23, 59))
                .build();
        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);

        CreateMenuSectionRequestDTO secReq = CreateMenuSectionRequestDTO.builder()
                .name("Cervezas Tiradas")
                .orderIndex(1)
                .build();
        MenuSectionDTO secDTO = menuService.addSection(branch.getId(), menuDTO.getId(), secReq);

        CreateMenuItemRequestDTO itemReq = CreateMenuItemRequestDTO.builder()
                .productId(product.getId())
                .price(4500.0)
                .isAvailable(true)
                .isOutOfStock(false)
                .build();
        MenuItemDTO itemDTO = menuService.addMenuItem(branch.getId(), menuDTO.getId(), secDTO.getId(), itemReq);

        // 3. Registrar visita histórica y review previa
        Visit visit = Visit.builder()
                .branch(branch)
                .customer(customer1)
                .status(VisitStatus.ACTIVE)
                .origin(VisitOrigin.WALK_IN)
                .visitDate(LocalDateTime.now().minusDays(1))
                .build();
        visit = entityManager.persist(visit);

        MenuItem persistedItem = entityManager.find(MenuItem.class, itemDTO.getId());
        Review review = Review.builder()
                .visit(visit)
                .menuItem(persistedItem)
                .rating(5)
                .comment("Excelente cerveza y atencion")
                .build();
        review = entityManager.persist(review);
        entityManager.flush();
        entityManager.clear();

        // 4. Intento de DELETE /api/v1/branches/{id} debe fallar con 409 por tener reserva futura PENDING
        ConflictException conflictEx = assertThrows(ConflictException.class, () ->
                branchService.deleteBranch(branch.getId(), owner.getEmail()));
        assertTrue(conflictEx.getMessage().toLowerCase().contains("cannot delete branch"));

        // 5. Se cancela la reserva futura
        reservationService.updateReservationStatus(res.getId(), ReservationStatus.CANCELLED, customer1.getEmail());
        entityManager.flush();
        entityManager.clear();

        // 6. Ahora DELETE /api/v1/branches/{id} tiene éxito
        branchService.deleteBranch(branch.getId(), owner.getEmail());
        entityManager.flush();
        entityManager.clear();

        // 7. Verificar que la sucursal quedó con deleted = true
        Branch deletedBranch = entityManager.find(Branch.class, branch.getId());
        assertNotNull(deletedBranch);
        assertTrue(deletedBranch.getDeleted());

        // 8. Desaparece de /api/v1/search
        SearchResponseDTO searchResult = searchService.search(new SearchRequestDTO(List.of("Patagonia Amber Ale"), 0, 10));
        assertTrue(searchResult.getResults().isEmpty(), "Sucursal eliminada no debe aparecer en los resultados de busqueda");

        // 9. Rechaza POST /api/v1/qr/scan con ResourceNotFoundException (404)
        ScanQrRequestDTO scanReq = new ScanQrRequestDTO(deletedBranch.getQrToken());
        assertThrows(ResourceNotFoundException.class, () ->
                visitService.checkInWithQr(scanReq, customer1.getEmail()));

        // 10. Visit y Review históricas persisten intactas
        Visit persistedVisit = entityManager.find(Visit.class, visit.getId());
        Review persistedReview = entityManager.find(Review.class, review.getId());
        assertNotNull(persistedVisit, "La visita historica debe persistir tras la baja logica");
        assertNotNull(persistedReview, "La resena historica debe persistir tras la baja logica");
        assertEquals(5, persistedReview.getRating());
    }

    @Test
    @DisplayName("Paso 3.3: Baja lógica de Product desactiva sus MenuItems, lo oculta de búsqueda y menús, y preserva Reviews")
    void testProductSoftDeleteHidesFromMenuAndSearchPreservingReviews() {
        // 1. Crear producto con términos normalizados
        Product product = Product.builder()
                .name("Gin Tonic Patagonia")
                .brand(brand)
                .category(ProductCategory.BEBIDA)
                .type(ProductType.INDIVIDUAL)
                .deleted(false)
                .build();
        product = entityManager.persist(product);

        // 2. Crear menú, sección e ítem
        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Menu Tragos")
                .isActive(true)
                .startTime(LocalTime.of(0, 0))
                .endTime(LocalTime.of(23, 59))
                .build();
        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);

        CreateMenuSectionRequestDTO secReq = CreateMenuSectionRequestDTO.builder()
                .name("Cocteleria")
                .orderIndex(1)
                .build();
        MenuSectionDTO secDTO = menuService.addSection(branch.getId(), menuDTO.getId(), secReq);

        CreateMenuItemRequestDTO itemReq = CreateMenuItemRequestDTO.builder()
                .productId(product.getId())
                .price(7500.0)
                .isAvailable(true)
                .isOutOfStock(false)
                .build();
        MenuItemDTO itemDTO = menuService.addMenuItem(branch.getId(), menuDTO.getId(), secDTO.getId(), itemReq);

        // 3. Crear Review asociada al MenuItem
        Visit visit = Visit.builder()
                .branch(branch)
                .customer(customer1)
                .status(VisitStatus.ACTIVE)
                .origin(VisitOrigin.WALK_IN)
                .visitDate(LocalDateTime.now().minusDays(2))
                .build();
        visit = entityManager.persist(visit);

        MenuItem persistedItem = entityManager.find(MenuItem.class, itemDTO.getId());
        Review review = Review.builder()
                .visit(visit)
                .menuItem(persistedItem)
                .rating(5)
                .comment("Increible Gin Tonic")
                .build();
        review = entityManager.persist(review);

        entityManager.flush();
        entityManager.clear();

        // 4. Verificar que antes de borrar aparece en la búsqueda
        SearchResponseDTO searchBefore = searchService.search(new SearchRequestDTO(List.of("Gin Tonic Patagonia"), 0, 10));
        assertEquals(1, searchBefore.getTotalElements(), "Antes de la baja debe ser encontrado");

        // 5. Ejecutar DELETE /api/v1/products/{id}
        productService.deleteProduct(product.getId(), owner.getEmail());
        entityManager.flush();
        entityManager.clear();

        // 6. Verificar que el producto quedó con deleted = true
        Product deletedProduct = entityManager.find(Product.class, product.getId());
        assertNotNull(deletedProduct);
        assertTrue(deletedProduct.getDeleted());

        // 7. Verificar que el MenuItem asociado fue desactivado (active = false, available = false)
        MenuItem deactivatedItem = entityManager.find(MenuItem.class, itemDTO.getId());
        assertNotNull(deactivatedItem);
        assertFalse(deactivatedItem.getActive(), "MenuItem debe quedar inactivo");
        assertFalse(deactivatedItem.getAvailable(), "MenuItem debe quedar no disponible");

        // 8. Oculto de la carta pública/actual
        MenuDTO activeMenu = menuService.getCurrentlyActiveMenu(branch.getId());
        assertTrue(activeMenu.getSections().get(0).getItems().isEmpty(), "MenuItem eliminado no debe aparecer en la carta activa");

        // 9. Oculto de /api/v1/search
        SearchResponseDTO searchAfter = searchService.search(new SearchRequestDTO(List.of("Gin Tonic Patagonia"), 0, 10));
        assertEquals(0, searchAfter.getTotalElements(), "Producto eliminado no debe satisfacer la busqueda");

        // 10. Review histórica asociada al producto/item persiste intacta en la base
        Review persistedReview = entityManager.find(Review.class, review.getId());
        assertNotNull(persistedReview, "La review historica del producto debe persistir intacta");
        assertEquals(5, persistedReview.getRating());
        assertEquals("Increible Gin Tonic", persistedReview.getComment());
    }
}
