package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductRepository;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.user.Manager;
import com.tallerwebi.user.Owner;
import com.tallerwebi.visit.ReviewRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MenuServiceImplTest {

    @Mock
    private MenuRepository menuRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private MenuServiceImpl menuService;

    private UUID branchId;
    private static final String OWNER_SUB = "owner-sub-123";
    private static final String MANAGER_SUB = "manager-sub-456";

    private Branch branch;
    private Owner owner;
    private Manager manager;
    private Brand brand;

    @BeforeEach
    void setUp() {
        branchId = UUID.randomUUID();
        owner = Owner.builder().id(UUID.randomUUID()).cognitoId(OWNER_SUB).email("owner@bar.com").build();
        manager = Manager.builder().id(UUID.randomUUID()).cognitoId(MANAGER_SUB).email("manager@bar.com").build();
        brand = Brand.builder().id(UUID.randomUUID()).name("Brand Test").owner(owner).build();
        authenticateAs(OWNER_SUB, "owner@bar.com");
        branch = Branch.builder()
                .id(branchId)
                .name("Branch Test")
                .establishmentType(EstablishmentType.RESTAURANT)
                .brand(brand)
                .manager(manager)
                .build();
    }

    @Test
    void testCreateMenu_Success() {
        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder()
                .name("Menú Almuerzo")
                .isActive(true)
                .startTime(LocalTime.of(12, 0))
                .endTime(LocalTime.of(16, 0))
                .build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.save(any(Menu.class))).thenAnswer(invocation -> {
            Menu m = invocation.getArgument(0);
            m.setId(UUID.randomUUID());
            return m;
        });

        MenuDTO result = menuService.createMenu(branchId, req);

        assertNotNull(result);
        assertEquals("Menú Almuerzo", result.getName());
        assertTrue(result.getIsActive());
        assertEquals(branchId, result.getBranchId());
        verify(menuRepository, times(1)).save(any(Menu.class));
    }

    @Test
    void testCreateMenu_BranchNotFound() {
        when(branchRepository.findById(branchId)).thenReturn(null);

        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder().name("Test").build();

        assertThrows(ResourceNotFoundException.class, () -> menuService.createMenu(branchId, req));
        verify(menuRepository, never()).save(any(Menu.class));
    }

    @Test
    void testAddSection_Success() {
        UUID menuId = UUID.randomUUID();
        Menu menu = Menu.builder()
                .id(menuId)
                .name("Menú Principal")
                .branch(branch)
                .build();

        CreateMenuSectionRequestDTO req = CreateMenuSectionRequestDTO.builder()
                .name("Entradas")
                .orderIndex(1)
                .build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.saveSection(any(MenuSection.class))).thenAnswer(invocation -> {
            MenuSection s = invocation.getArgument(0);
            s.setId(UUID.randomUUID());
            return s;
        });

        MenuSectionDTO result = menuService.addSection(branchId, menuId, req);

        assertNotNull(result);
        assertEquals("Entradas", result.getName());
        assertEquals(1, result.getOrderIndex());
        assertEquals(menuId, result.getMenuId());
    }

    @Test
    void testCreateMenu_ForeignUserIsDenied() {
        authenticateAs("attacker-sub-999", "attacker@evil.com");
        when(branchRepository.findById(branchId)).thenReturn(branch);

        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder().name("Hack").build();

        assertThrows(AccessDeniedException.class, () -> menuService.createMenu(branchId, req));
        verify(menuRepository, never()).save(any(Menu.class));
    }

    @Test
    void testCreateMenu_WithoutAuthenticationIsDenied() {
        SecurityContextHolder.clearContext();
        when(branchRepository.findById(branchId)).thenReturn(branch);

        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder().name("Hack").build();

        assertThrows(AccessDeniedException.class, () -> menuService.createMenu(branchId, req));
        verify(menuRepository, never()).save(any(Menu.class));
    }

    @Test
    void testCreateMenu_AssignedManagerIsAllowed() {
        authenticateAs(MANAGER_SUB, "manager@bar.com");
        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.save(any(Menu.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder().name("Manager Menu").build();

        assertNotNull(menuService.createMenu(branchId, req));
        verify(menuRepository, times(1)).save(any(Menu.class));
    }

    @Test
    void testAddSection_ForeignUserIsDenied() {
        authenticateAs("attacker-sub-999", "attacker@evil.com");
        when(branchRepository.findById(branchId)).thenReturn(branch);

        CreateMenuSectionRequestDTO req = CreateMenuSectionRequestDTO.builder().name("Hack").build();

        assertThrows(AccessDeniedException.class, () -> menuService.addSection(branchId, UUID.randomUUID(), req));
        verify(menuRepository, never()).saveSection(any(MenuSection.class));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String subject, String email) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(subject)
                .claim("email", email)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, java.util.List.of()));
    }

    @Test
    void testGetActiveMenus_FiltersCorrectly() {
        Menu activeMenu = Menu.builder()
                .id(UUID.randomUUID())
                .name("Active All Day")
                .isActive(true)
                .branch(branch)
                .sections(new ArrayList<>())
                .build();

        Menu inactiveMenu = Menu.builder()
                .id(UUID.randomUUID())
                .name("Inactive Menu")
                .isActive(false)
                .branch(branch)
                .sections(new ArrayList<>())
                .build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findByBranchId(branchId)).thenReturn(List.of(activeMenu, inactiveMenu));

        List<MenuDTO> result = menuService.getActiveMenusByBranch(branchId);

        assertEquals(1, result.size());
        assertEquals("Active All Day", result.get(0).getName());
    }

    @Test
    void testGetMenusByBranch_OwnerSeesAllMenus() {
        authenticateAs(OWNER_SUB, "owner@bar.com");
        Menu active = Menu.builder().id(UUID.randomUUID()).name("Activo").isActive(true).branch(branch).build();
        Menu inactive = Menu.builder().id(UUID.randomUUID()).name("Inactivo").isActive(false).branch(branch).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findByBranchId(branchId)).thenReturn(List.of(active, inactive));

        List<MenuDTO> result = menuService.getMenusByBranch(branchId);
        assertEquals(2, result.size());
    }

    @Test
    void testGetMenusByBranch_UnauthenticatedOrCustomerSeesOnlyActiveMenus() {
        SecurityContextHolder.clearContext();
        Menu active = Menu.builder().id(UUID.randomUUID()).name("Activo").isActive(true).branch(branch).build();
        Menu inactive = Menu.builder().id(UUID.randomUUID()).name("Inactivo").isActive(false).branch(branch).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findByBranchId(branchId)).thenReturn(List.of(active, inactive));

        List<MenuDTO> result = menuService.getMenusByBranch(branchId);
        assertEquals(1, result.size());
        assertEquals("Activo", result.get(0).getName());
    }

    @Test
    @DisplayName("updateMenu exitoso modifica atributos y retorna MenuDTO")
    void testUpdateMenu_Success() {
        UUID menuId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).name("Original").isActive(true).build();
        UpdateMenuRequestDTO req = UpdateMenuRequestDTO.builder().name("Renombrado").isActive(false).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.update(any(Menu.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MenuDTO dto = menuService.updateMenu(branchId, menuId, req);

        assertNotNull(dto);
        assertEquals("Renombrado", dto.getName());
        assertFalse(dto.getIsActive());
    }

    @Test
    @DisplayName("updateMenu con menú de otra sucursal lanza ResourceNotFoundException (HTTP 404)")
    void testUpdateMenu_BranchMismatchThrows404() {
        UUID menuId = UUID.randomUUID();
        Branch otherBranch = Branch.builder().id(UUID.randomUUID()).build();
        Menu menu = Menu.builder().id(menuId).branch(otherBranch).name("Original").build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));

        assertThrows(ResourceNotFoundException.class,
                () -> menuService.updateMenu(branchId, menuId, UpdateMenuRequestDTO.builder().name("X").build()));
    }

    @Test
    @DisplayName("deleteMenu desactiva el menú y todos sus ítems lógicamente")
    void testDeleteMenu_DeactivatesMenuAndItems() {
        UUID menuId = UUID.randomUUID();
        MenuItem item = MenuItem.builder().id(UUID.randomUUID()).active(true).available(true).build();
        MenuSection sec = MenuSection.builder().id(UUID.randomUUID()).items(new ArrayList<>(List.of(item))).build();
        Menu menu = Menu.builder().id(menuId).branch(branch).isActive(true).sections(new ArrayList<>(List.of(sec))).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));

        menuService.deleteMenu(branchId, menuId);

        assertTrue(menu.getDeleted());
        assertFalse(menu.getIsActive());
        assertFalse(item.getActive());
        assertFalse(item.getAvailable());
        verify(menuRepository).updateItem(item);
        verify(menuRepository).update(menu);
    }

    @Test
    @DisplayName("deleteMenu sobre un menú ya eliminado (deleted = true) lanza ResourceNotFoundException (HTTP 404)")
    void testDeleteMenu_AlreadyDeletedThrows404() {
        UUID menuId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).isActive(false).deleted(true).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));

        assertThrows(ResourceNotFoundException.class, () -> menuService.deleteMenu(branchId, menuId));
    }

    @Test
    @DisplayName("updateSection exitoso modifica nombre y orden")
    void testUpdateSection_Success() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).name("Postres").orderIndex(1).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(menuRepository.updateSection(sec)).thenReturn(sec);

        UpdateMenuSectionRequestDTO req = UpdateMenuSectionRequestDTO.builder().name("Dulces").orderIndex(5).build();
        MenuSectionDTO dto = menuService.updateSection(branchId, menuId, sectionId, req);

        assertNotNull(dto);
        assertEquals("Dulces", dto.getName());
        assertEquals(5, dto.getOrderIndex());
    }

    @Test
    @DisplayName("deleteSection cuando contiene ítems con reseñas lanza ConflictException (HTTP 409)")
    void testDeleteSection_WithReviewsThrowsConflict() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuItem item = MenuItem.builder().id(UUID.randomUUID()).ratingsCount(3L).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).items(List.of(item)).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));

        assertThrows(ConflictException.class,
                () -> menuService.deleteSection(branchId, menuId, sectionId));
    }

    @Test
    @DisplayName("deleteSection sin reseñas elimina la sección")
    void testDeleteSection_WithoutReviewsDeletes() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).sections(new ArrayList<>()).build();
        MenuItem item = MenuItem.builder().id(UUID.randomUUID()).ratingsCount(0L).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).items(List.of(item)).build();
        menu.getSections().add(sec);

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(reviewRepository.existsByMenuItemId(item.getId())).thenReturn(false);

        menuService.deleteSection(branchId, menuId, sectionId);

        verify(menuRepository).deleteSection(sec);
        assertFalse(menu.getSections().contains(sec));
    }

    @Test
    @DisplayName("addMenuItem exitoso persiste y retorna MenuItemDTO")
    void testAddMenuItem_Success() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).items(new ArrayList<>()).build();
        Product product = Product.builder().id(prodId).brand(brand).name("Cerveza IPA").build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(productRepository.findById(prodId)).thenReturn(product);
        when(menuRepository.findItemBySectionAndProduct(sectionId, prodId)).thenReturn(Optional.empty());
        when(menuRepository.saveItem(any(MenuItem.class))).thenAnswer(invocation -> {
            MenuItem i = invocation.getArgument(0);
            i.setId(UUID.randomUUID());
            return i;
        });

        CreateMenuItemRequestDTO req = CreateMenuItemRequestDTO.builder().productId(prodId).price(1200.0).build();
        MenuItemDTO dto = menuService.addMenuItem(branchId, menuId, sectionId, req);

        assertNotNull(dto);
        assertEquals(1200.0, dto.getPrice());
        assertEquals("Cerveza IPA", dto.getName());
    }

    @Test
    @DisplayName("addMenuItem con producto de otra marca lanza AccessDeniedException (HTTP 403)")
    void testAddMenuItem_CrossBrandThrowsAccessDenied() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).build();

        Brand otherBrand = Brand.builder().id(UUID.randomUUID()).name("Other").build();
        Product foreignProduct = Product.builder().id(prodId).brand(otherBrand).name("Vino").build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(productRepository.findById(prodId)).thenReturn(foreignProduct);

        CreateMenuItemRequestDTO req = CreateMenuItemRequestDTO.builder().productId(prodId).price(1200.0).build();

        assertThrows(AccessDeniedException.class,
                () -> menuService.addMenuItem(branchId, menuId, sectionId, req));
    }

    @Test
    @DisplayName("addMenuItem con ítem activo duplicado en la sección lanza ConflictException (HTTP 409)")
    void testAddMenuItem_DuplicateActiveThrowsConflict() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).build();
        Product product = Product.builder().id(prodId).brand(brand).build();
        MenuItem existingActive = MenuItem.builder().id(UUID.randomUUID()).active(true).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(productRepository.findById(prodId)).thenReturn(product);
        when(menuRepository.findItemBySectionAndProduct(sectionId, prodId)).thenReturn(Optional.of(existingActive));

        CreateMenuItemRequestDTO req = CreateMenuItemRequestDTO.builder().productId(prodId).price(1200.0).build();

        assertThrows(ConflictException.class,
                () -> menuService.addMenuItem(branchId, menuId, sectionId, req));
    }

    @Test
    @DisplayName("addMenuItem con ítem inactivo previo reactiva el ítem")
    void testAddMenuItem_ReactivatesSoftDeletedItem() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).build();
        Product product = Product.builder().id(prodId).brand(brand).name("Cerveza").build();
        MenuItem existingInactive = MenuItem.builder().id(UUID.randomUUID()).product(product).active(false).available(false).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(productRepository.findById(prodId)).thenReturn(product);
        when(menuRepository.findItemBySectionAndProduct(sectionId, prodId)).thenReturn(Optional.of(existingInactive));
        when(menuRepository.updateItem(existingInactive)).thenReturn(existingInactive);

        CreateMenuItemRequestDTO req = CreateMenuItemRequestDTO.builder().productId(prodId).price(2000.0).build();
        MenuItemDTO dto = menuService.addMenuItem(branchId, menuId, sectionId, req);

        assertNotNull(dto);
        assertTrue(existingInactive.getActive());
        assertEquals(2000.0, existingInactive.getPrice());
    }

    @Test
    @DisplayName("updateMenuItem modifica precio y disponibilidad")
    void testUpdateMenuItem_Success() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).build();
        MenuItem item = MenuItem.builder().id(itemId).menuSection(sec).price(100.0).available(true).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(menuRepository.findItemById(itemId)).thenReturn(Optional.of(item));
        when(menuRepository.updateItem(item)).thenReturn(item);

        UpdateMenuItemRequestDTO req = UpdateMenuItemRequestDTO.builder().price(150.0).isAvailable(false).build();
        MenuItemDTO dto = menuService.updateMenuItem(branchId, menuId, sectionId, itemId, req);

        assertNotNull(dto);
        assertEquals(150.0, item.getPrice());
        assertFalse(item.getAvailable());
    }

    @Test
    @DisplayName("deleteMenuItem aplica baja lógica al ítem")
    void testDeleteMenuItem_Success() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).build();
        MenuItem item = MenuItem.builder().id(itemId).menuSection(sec).active(true).available(true).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(menuRepository.findItemById(itemId)).thenReturn(Optional.of(item));

        menuService.deleteMenuItem(branchId, menuId, sectionId, itemId);

        assertFalse(item.getActive());
        assertFalse(item.getAvailable());
        verify(menuRepository).updateItem(item);
    }

    @Test
    @DisplayName("updateStock modifica outOfStock del ítem de la sucursal")
    void testUpdateStock_Success() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).build();
        MenuItem item = MenuItem.builder().id(itemId).menuSection(sec).outOfStock(false).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findItemById(itemId)).thenReturn(Optional.of(item));
        when(menuRepository.updateItem(item)).thenReturn(item);

        UpdateStockRequestDTO req = UpdateStockRequestDTO.builder().outOfStock(true).build();
        MenuItemDTO dto = menuService.updateStock(branchId, itemId, req);

        assertNotNull(dto);
        assertTrue(item.getOutOfStock());
    }

    @Test
    @DisplayName("updateStock con ítem de otra sucursal lanza ResourceNotFoundException (HTTP 404)")
    void testUpdateStock_OtherBranchThrows404() {
        UUID itemId = UUID.randomUUID();
        Branch otherBranch = Branch.builder().id(UUID.randomUUID()).build();
        Menu menu = Menu.builder().branch(otherBranch).build();
        MenuSection sec = MenuSection.builder().menu(menu).build();
        MenuItem item = MenuItem.builder().id(itemId).menuSection(sec).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findItemById(itemId)).thenReturn(Optional.of(item));

        UpdateStockRequestDTO req = UpdateStockRequestDTO.builder().outOfStock(true).build();

        assertThrows(ResourceNotFoundException.class,
                () -> menuService.updateStock(branchId, itemId, req));
    }

    @Test
    @DisplayName("updateMenuItem sobre ítem con active = false lanza ResourceNotFoundException (HTTP 404)")
    void testUpdateMenuItem_ItemInactiveThrows404() {
        UUID menuId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        Menu menu = Menu.builder().id(menuId).branch(branch).deleted(false).build();
        MenuSection sec = MenuSection.builder().id(sectionId).menu(menu).build();
        MenuItem item = MenuItem.builder().id(itemId).menuSection(sec).active(false).available(false).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.findSectionById(sectionId)).thenReturn(Optional.of(sec));
        when(menuRepository.findItemById(itemId)).thenReturn(Optional.of(item));

        UpdateMenuItemRequestDTO req = UpdateMenuItemRequestDTO.builder().price(150.0).build();

        assertThrows(ResourceNotFoundException.class,
                () -> menuService.updateMenuItem(branchId, menuId, sectionId, itemId, req));
    }

    @Test
    @DisplayName("updateStock sobre ítem con active = false lanza ResourceNotFoundException (HTTP 404)")
    void testUpdateStock_ItemInactiveThrows404() {
        UUID itemId = UUID.randomUUID();
        Menu menu = Menu.builder().branch(branch).deleted(false).build();
        MenuSection sec = MenuSection.builder().menu(menu).build();
        MenuItem item = MenuItem.builder().id(itemId).menuSection(sec).active(false).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findItemById(itemId)).thenReturn(Optional.of(item));

        UpdateStockRequestDTO req = UpdateStockRequestDTO.builder().outOfStock(true).build();

        assertThrows(ResourceNotFoundException.class,
                () -> menuService.updateStock(branchId, itemId, req));
    }

    @Test
    @DisplayName("updateStock sobre ítem de menú con deleted = true lanza ResourceNotFoundException (HTTP 404)")
    void testUpdateStock_MenuDeletedThrows404() {
        UUID itemId = UUID.randomUUID();
        Menu menu = Menu.builder().branch(branch).deleted(true).build();
        MenuSection sec = MenuSection.builder().menu(menu).build();
        MenuItem item = MenuItem.builder().id(itemId).menuSection(sec).active(true).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findItemById(itemId)).thenReturn(Optional.of(item));

        UpdateStockRequestDTO req = UpdateStockRequestDTO.builder().outOfStock(true).build();

        assertThrows(ResourceNotFoundException.class,
                () -> menuService.updateStock(branchId, itemId, req));
    }
}
