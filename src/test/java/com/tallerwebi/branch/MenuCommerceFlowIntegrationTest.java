package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductCategory;
import com.tallerwebi.product.ProductRepositoryImpl;
import com.tallerwebi.product.ProductType;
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
        MenuServiceImpl.class,
        MenuRepositoryImpl.class,
        BranchRepositoryImpl.class,
        ProductRepositoryImpl.class,
        ReviewRepositoryImpl.class,
        VisitRepositoryImpl.class,
        UserRepositoryImpl.class,
        SearchServiceImpl.class,
        SearchRepositoryImpl.class
})
public class MenuCommerceFlowIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private MenuService menuService;

    @Autowired
    private SearchService searchService;

    @Autowired
    private ReviewRepository reviewRepository;

    private Owner owner;
    private Brand brand;
    private Branch branch;
    private Product product;
    private Customer customer;
    private Visit visit;

    private static final String OWNER_SUB = "owner-sub-" + UUID.randomUUID();
    private static final String OWNER_EMAIL = "owner@commerceflow.com";

    @BeforeEach
    void setUp() {
        authenticateAs(OWNER_SUB, OWNER_EMAIL);

        owner = Owner.builder()
                .cognitoId(OWNER_SUB)
                .email(OWNER_EMAIL)
                .fullName("Owner Test")
                .active(true)
                .build();
        entityManager.persist(owner);

        brand = Brand.builder()
                .name("Craft Brewery")
                .owner(owner)
                .build();
        entityManager.persist(brand);

        branch = Branch.builder()
                .name("Craft Brewery Downtown")
                .establishmentType(EstablishmentType.BAR)
                .brand(brand)
                .capacity(100L)
                .qrToken(UUID.randomUUID().toString())
                .build();
        entityManager.persist(branch);

        product = Product.builder()
                .name("Honey Beer 500ml")
                .brand(brand)
                .category(ProductCategory.BEBIDA)
                .type(ProductType.INDIVIDUAL)
                .build();
        entityManager.persist(product);

        customer = Customer.builder()
                .cognitoId("cust-" + UUID.randomUUID())
                .email("customer@test.com")
                .fullName("Comensal Fiel")
                .active(true)
                .build();
        entityManager.persist(customer);

        visit = Visit.builder()
                .branch(branch)
                .customer(customer)
                .status(VisitStatus.ACTIVE)
                .origin(VisitOrigin.WALK_IN)
                .visitDate(LocalDateTime.now())
                .build();
        entityManager.persist(visit);

        entityManager.flush();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String sub, String email) {
        Jwt jwt = Jwt.withTokenValue("mock-token")
                .header("alg", "none")
                .claim("sub", sub)
                .claim("email", email)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    @Test
    @DisplayName("Flujo Comercial Completo: Menú -> Sección -> Ítem -> Stock -> Review -> Baja Lógica -> Integridad FK")
    void testFullCommerceFlow() {
        // 1. Crear Menú
        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Carta Principal 2026")
                .isActive(true)
                .startTime(LocalTime.of(18, 0))
                .endTime(LocalTime.of(3, 0))
                .build();

        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);
        assertNotNull(menuDTO);
        assertNotNull(menuDTO.getId());
        assertEquals("Carta Principal 2026", menuDTO.getName());

        // 2. Crear Sección
        CreateMenuSectionRequestDTO sectionReq = CreateMenuSectionRequestDTO.builder()
                .name("Cervezas Tiradas")
                .orderIndex(1)
                .build();

        MenuSectionDTO sectionDTO = menuService.addSection(branch.getId(), menuDTO.getId(), sectionReq);
        assertNotNull(sectionDTO);
        assertNotNull(sectionDTO.getId());
        assertEquals("Cervezas Tiradas", sectionDTO.getName());
        entityManager.flush();
        entityManager.clear();

        // 3. Agregar Ítem a la Sección
        CreateMenuItemRequestDTO itemReq = CreateMenuItemRequestDTO.builder()
                .productId(product.getId())
                .price(3500.0)
                .isAvailable(true)
                .isOutOfStock(false)
                .build();

        MenuItemDTO itemDTO = menuService.addMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(), itemReq);
        assertNotNull(itemDTO);
        assertNotNull(itemDTO.getId());
        assertEquals(3500.0, itemDTO.getPrice());
        assertTrue(itemDTO.getAvailable());
        assertTrue(itemDTO.getActive());
        assertFalse(itemDTO.getOutOfStock());
        entityManager.flush();
        entityManager.clear();

        // Verificar que el ítem figura en los menús de la sucursal
        List<MenuDTO> menus = menuService.getMenusByBranch(branch.getId());
        assertEquals(1, menus.size());
        assertEquals(1, menus.get(0).getSections().size());
        assertEquals(1, menus.get(0).getSections().get(0).getItems().size());
        assertEquals("Honey Beer 500ml", menus.get(0).getSections().get(0).getItems().get(0).getName());

        // 4. Actualizar Stock (PATCH /items/{itemId}/stock)
        UpdateStockRequestDTO stockReq = UpdateStockRequestDTO.builder()
                .outOfStock(true)
                .build();

        MenuItemDTO stockUpdated = menuService.updateStock(branch.getId(), itemDTO.getId(), stockReq);
        assertTrue(stockUpdated.getOutOfStock());

        // 5. Vincular una Reseña al Ítem y a la Visita
        MenuItem managedItem = entityManager.find(MenuItem.class, itemDTO.getId());
        managedItem.setRatingsCount(1L);
        managedItem.setAverageRating(5.0);
        entityManager.persist(managedItem);

        Review review = Review.builder()
                .visit(visit)
                .menuItem(managedItem)
                .rating(5)
                .comment("Increíble cerveza Honey, muy recomendada!")
                .build();
        reviewRepository.save(review);
        entityManager.flush();

        // 6. Baja Lógica del Ítem (DELETE /items/{itemId})
        menuService.deleteMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(), itemDTO.getId());
        entityManager.flush();
        entityManager.clear();

        // 7. Verificación de Integridad y Ocultamiento
        // a) El ítem ya NO figura en los listados de menús de la sucursal
        List<MenuDTO> menusAfterDelete = menuService.getMenusByBranch(branch.getId());
        assertEquals(1, menusAfterDelete.size());
        assertEquals(1, menusAfterDelete.get(0).getSections().size());
        assertTrue(menusAfterDelete.get(0).getSections().get(0).getItems().isEmpty(),
                "El ítem eliminado lógicamente no debe figurar en la respuesta del menú");

        // b) La reseña permanece intacta en la base de datos sin violar claves foráneas
        Review persistedReview = reviewRepository.findById(review.getId());
        assertNotNull(persistedReview, "La reseña debe conservarse intacta para métricas y auditoría");
        assertEquals(5, persistedReview.getRating());
        assertEquals(managedItem.getId(), persistedReview.getMenuItem().getId());

        // c) El MenuItem persiste en la base de datos con active = false
        MenuItem softDeletedItem = entityManager.find(MenuItem.class, itemDTO.getId());
        assertNotNull(softDeletedItem);
        assertFalse(softDeletedItem.getActive());

        // d) Intentar eliminar la sección físicamente debe lanzar ConflictException (409) debido a la reseña
        assertThrows(ConflictException.class, () ->
                menuService.deleteSection(branch.getId(), menuDTO.getId(), sectionDTO.getId()));

        // e) Eliminar el menú aplica baja lógica y desactiva el menú sin romper la FK de la reseña
        menuService.deleteMenu(branch.getId(), menuDTO.getId());
        entityManager.flush();

        Menu finalMenu = entityManager.find(Menu.class, menuDTO.getId());
        assertNotNull(finalMenu);
        assertTrue(finalMenu.getDeleted());
        assertFalse(finalMenu.getIsActive());
    }

    @Test
    @DisplayName("Escenario 1: Ítem activo aparece en Search y desaparece tras DELETE lógico de ítem")
    void testScenario1_ActiveItemInSearch_DisappearsAfterLogicalDelete() {
        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Carta Search Test")
                .isActive(true)
                .build();
        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);

        MenuSectionDTO sectionDTO = menuService.addSection(branch.getId(), menuDTO.getId(),
                CreateMenuSectionRequestDTO.builder().name("Cervezas").orderIndex(1).build());

        MenuItemDTO itemDTO = menuService.addMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(),
                CreateMenuItemRequestDTO.builder()
                        .productId(product.getId())
                        .price(3500.0)
                        .isAvailable(true)
                        .isOutOfStock(false)
                        .build());

        entityManager.flush();
        entityManager.clear();

        // 1. Debe aparecer en Search
        SearchResponseDTO searchBefore = searchService.search(new SearchRequestDTO(List.of("Honey Beer"), 0, 10));
        assertEquals(1, searchBefore.getTotalElements());
        assertEquals(branch.getId(), searchBefore.getResults().get(0).getBranchId());

        // 2. Ejecutar baja lógica del ítem
        menuService.deleteMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(), itemDTO.getId());
        entityManager.flush();
        entityManager.clear();

        // 3. Ya NO debe aparecer en Search
        SearchResponseDTO searchAfter = searchService.search(new SearchRequestDTO(List.of("Honey Beer"), 0, 10));
        assertEquals(0, searchAfter.getTotalElements());
        assertTrue(searchAfter.getResults().isEmpty());
    }

    @Test
    @DisplayName("Escenario 2: Menú pausado visible para dueño en GET /menus pero excluido de Search")
    void testScenario2_PausedMenu_VisibleToOwner_ExcludedFromSearch() {
        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Carta Pausada")
                .isActive(false)
                .build();
        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);

        MenuSectionDTO sectionDTO = menuService.addSection(branch.getId(), menuDTO.getId(),
                CreateMenuSectionRequestDTO.builder().name("Cervezas").orderIndex(1).build());

        menuService.addMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(),
                CreateMenuItemRequestDTO.builder()
                        .productId(product.getId())
                        .price(3500.0)
                        .isAvailable(true)
                        .isOutOfStock(false)
                        .build());

        entityManager.flush();
        entityManager.clear();

        // 1. Visible para el dueño en GET /menus
        List<MenuDTO> ownerMenus = menuService.getMenusByBranch(branch.getId());
        assertEquals(1, ownerMenus.size());
        assertEquals("Carta Pausada", ownerMenus.get(0).getName());
        assertFalse(ownerMenus.get(0).getIsActive());
        // The internal "deleted" flag is not exposed by MenuDTO: a paused menu is still persisted with deleted = false
        assertFalse(entityManager.find(Menu.class, menuDTO.getId()).getDeleted());

        // 2. Excluido de Search
        SearchResponseDTO search = searchService.search(new SearchRequestDTO(List.of("Honey Beer"), 0, 10));
        assertEquals(0, search.getTotalElements());
    }

    @Test
    @DisplayName("Escenario 3: Menú eliminado no aparece en GET /menus ni en Search, y lanza 404 en consulta/edición")
    void testScenario3_DeletedMenu_HiddenEverywhere_Throws404OnMutations() {
        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Carta a Eliminar")
                .isActive(true)
                .build();
        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);

        MenuSectionDTO sectionDTO = menuService.addSection(branch.getId(), menuDTO.getId(),
                CreateMenuSectionRequestDTO.builder().name("Cervezas").orderIndex(1).build());

        menuService.addMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(),
                CreateMenuItemRequestDTO.builder()
                        .productId(product.getId())
                        .price(3500.0)
                        .isAvailable(true)
                        .isOutOfStock(false)
                        .build());

        entityManager.flush();
        entityManager.clear();

        // Eliminar el menú
        menuService.deleteMenu(branch.getId(), menuDTO.getId());
        entityManager.flush();
        entityManager.clear();

        // 1. No aparece para el dueño en GET /menus
        List<MenuDTO> ownerMenus = menuService.getMenusByBranch(branch.getId());
        assertTrue(ownerMenus.isEmpty());

        // 2. No aparece en Search
        SearchResponseDTO search = searchService.search(new SearchRequestDTO(List.of("Honey Beer"), 0, 10));
        assertEquals(0, search.getTotalElements());

        // 3. Devuelve 404 en GET /menus/{menuId}
        assertThrows(ResourceNotFoundException.class, () ->
                menuService.getMenuById(menuDTO.getId()));

        // 4. Devuelve 404 en PUT /menus/{menuId}
        assertThrows(ResourceNotFoundException.class, () ->
                menuService.updateMenu(branch.getId(), menuDTO.getId(),
                        UpdateMenuRequestDTO.builder().name("Nuevo Nombre").isActive(true).build()));

        // 5. Devuelve 404 en DELETE /menus/{menuId} reiterado
        assertThrows(ResourceNotFoundException.class, () ->
                menuService.deleteMenu(branch.getId(), menuDTO.getId()));
    }

    @Test
    @DisplayName("Escenario 4: PATCH stock y PUT sobre ítem con active = false devuelven 404 Not Found")
    void testScenario4_MutationsOnInactiveItem_Throw404() {
        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Carta Activa")
                .isActive(true)
                .build();
        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);

        MenuSectionDTO sectionDTO = menuService.addSection(branch.getId(), menuDTO.getId(),
                CreateMenuSectionRequestDTO.builder().name("Cervezas").orderIndex(1).build());

        MenuItemDTO itemDTO = menuService.addMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(),
                CreateMenuItemRequestDTO.builder()
                        .productId(product.getId())
                        .price(3500.0)
                        .isAvailable(true)
                        .isOutOfStock(false)
                        .build());

        // Dar de baja el ítem
        menuService.deleteMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(), itemDTO.getId());
        entityManager.flush();
        entityManager.clear();

        // 1. PATCH /items/{itemId}/stock -> 404
        assertThrows(ResourceNotFoundException.class, () ->
                menuService.updateStock(branch.getId(), itemDTO.getId(),
                        UpdateStockRequestDTO.builder().outOfStock(true).build()));

        // 2. PUT /items/{itemId} -> 404
        assertThrows(ResourceNotFoundException.class, () ->
                menuService.updateMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(), itemDTO.getId(),
                        UpdateMenuItemRequestDTO.builder().price(4000.0).isAvailable(true).build()));
    }

    @Test
    @DisplayName("Escenario 5: DELETE /menus/{menuId} preserva las Review existentes sin error de FK")
    void testScenario5_DeleteMenu_PreservesExistingReviewsWithoutFkError() {
        CreateMenuRequestDTO menuReq = CreateMenuRequestDTO.builder()
                .name("Carta con Reseñas")
                .isActive(true)
                .build();
        MenuDTO menuDTO = menuService.createMenu(branch.getId(), menuReq);

        MenuSectionDTO sectionDTO = menuService.addSection(branch.getId(), menuDTO.getId(),
                CreateMenuSectionRequestDTO.builder().name("Cervezas").orderIndex(1).build());

        MenuItemDTO itemDTO = menuService.addMenuItem(branch.getId(), menuDTO.getId(), sectionDTO.getId(),
                CreateMenuItemRequestDTO.builder()
                        .productId(product.getId())
                        .price(3500.0)
                        .isAvailable(true)
                        .isOutOfStock(false)
                        .build());

        MenuItem managedItem = entityManager.find(MenuItem.class, itemDTO.getId());
        managedItem.setRatingsCount(1L);
        managedItem.setAverageRating(5.0);
        entityManager.persist(managedItem);

        Review review = Review.builder()
                .visit(visit)
                .menuItem(managedItem)
                .rating(5)
                .comment("Excelente cerveza artesanal!")
                .build();
        reviewRepository.save(review);
        entityManager.flush();
        entityManager.clear();

        // Ejecutar baja lógica del Menú
        menuService.deleteMenu(branch.getId(), menuDTO.getId());
        entityManager.flush();
        entityManager.clear();

        // Verificar que la reseña sigue intacta en la base de datos
        Review persistedReview = reviewRepository.findById(review.getId());
        assertNotNull(persistedReview);
        assertEquals(5, persistedReview.getRating());
        assertEquals("Excelente cerveza artesanal!", persistedReview.getComment());
        assertEquals(managedItem.getId(), persistedReview.getMenuItem().getId());

        // Verificar que el menú fue marcado como deleted y los ítems como inactive
        Menu deletedMenu = entityManager.find(Menu.class, menuDTO.getId());
        assertNotNull(deletedMenu);
        assertTrue(deletedMenu.getDeleted());
        assertFalse(deletedMenu.getIsActive());

        MenuItem softDeletedItem = entityManager.find(MenuItem.class, itemDTO.getId());
        assertNotNull(softDeletedItem);
        assertFalse(softDeletedItem.getActive());
        assertFalse(softDeletedItem.getAvailable());
    }
}
