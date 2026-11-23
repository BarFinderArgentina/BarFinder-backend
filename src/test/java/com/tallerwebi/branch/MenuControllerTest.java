package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.reflect.Method;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MenuControllerTest {

    @Mock
    private MenuService menuService;

    @InjectMocks
    private MenuController menuController;

    private UUID branchId;
    private UUID menuId;

    @BeforeEach
    void setUp() {
        branchId = UUID.randomUUID();
        menuId = UUID.randomUUID();
    }

    @Test
    void testCreateMenu() {
        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder()
                .name("Menú Noche")
                .isActive(true)
                .startTime(LocalTime.of(19, 0))
                .endTime(LocalTime.of(2, 0))
                .build();

        MenuDTO dto = MenuDTO.builder()
                .id(menuId)
                .branchId(branchId)
                .name("Menú Noche")
                .isActive(true)
                .build();

        when(menuService.createMenu(eq(branchId), eq(req))).thenReturn(dto);

        ResponseEntity<MenuDTO> response = menuController.createMenu(branchId, req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Menú Noche", response.getBody().getName());
    }

    @Test
    void testAddSection() {
        CreateMenuSectionRequestDTO req = CreateMenuSectionRequestDTO.builder()
                .name("Postres")
                .orderIndex(3)
                .build();

        MenuSectionDTO sectionDTO = MenuSectionDTO.builder()
                .id(UUID.randomUUID())
                .menuId(menuId)
                .name("Postres")
                .orderIndex(3)
                .build();

        when(menuService.addSection(eq(branchId), eq(menuId), eq(req))).thenReturn(sectionDTO);

        ResponseEntity<MenuSectionDTO> response = menuController.addSection(branchId, menuId, req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Postres", response.getBody().getName());
    }

    @Test
    void testGetActiveMenus() {
        MenuDTO dto = MenuDTO.builder()
                .id(menuId)
                .name("Menú Activo")
                .isCurrentlyAvailable(true)
                .build();

        when(menuService.getActiveMenusByBranch(branchId)).thenReturn(List.of(dto));

        ResponseEntity<List<MenuDTO>> response = menuController.getActiveMenus(branchId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Menú Activo", response.getBody().get(0).getName());
    }

    @Test
    @DisplayName("updateMenu edita menú y retorna 200 OK")
    void testUpdateMenu() {
        UpdateMenuRequestDTO req = UpdateMenuRequestDTO.builder().name("Menú Editado").isActive(true).build();
        MenuDTO dto = MenuDTO.builder().id(menuId).name("Menú Editado").build();

        when(menuService.updateMenu(eq(branchId), eq(menuId), eq(req))).thenReturn(dto);

        ResponseEntity<MenuDTO> response = menuController.updateMenu(branchId, menuId, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Menú Editado", response.getBody().getName());
    }

    @Test
    @DisplayName("deleteMenu da de baja el menú y retorna 204 No Content")
    void testDeleteMenu() {
        ResponseEntity<Void> response = menuController.deleteMenu(branchId, menuId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(menuService).deleteMenu(branchId, menuId);
    }

    @Test
    @DisplayName("updateSection edita la sección y retorna 200 OK")
    void testUpdateSection() {
        UUID sectionId = UUID.randomUUID();
        UpdateMenuSectionRequestDTO req = UpdateMenuSectionRequestDTO.builder().name("Postres Especiales").orderIndex(2).build();
        MenuSectionDTO dto = MenuSectionDTO.builder().id(sectionId).name("Postres Especiales").build();

        when(menuService.updateSection(eq(branchId), eq(menuId), eq(sectionId), eq(req))).thenReturn(dto);

        ResponseEntity<MenuSectionDTO> response = menuController.updateSection(branchId, menuId, sectionId, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Postres Especiales", response.getBody().getName());
    }

    @Test
    @DisplayName("deleteSection elimina sección y retorna 204 No Content")
    void testDeleteSection() {
        UUID sectionId = UUID.randomUUID();

        ResponseEntity<Void> response = menuController.deleteSection(branchId, menuId, sectionId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(menuService).deleteSection(branchId, menuId, sectionId);
    }

    @Test
    @DisplayName("addMenuItem agrega ítem y retorna 201 Created")
    void testAddMenuItem() {
        UUID sectionId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        CreateMenuItemRequestDTO req = CreateMenuItemRequestDTO.builder().productId(prodId).price(1500.0).build();
        MenuItemDTO dto = MenuItemDTO.builder().id(UUID.randomUUID()).price(1500.0).build();

        when(menuService.addMenuItem(eq(branchId), eq(menuId), eq(sectionId), eq(req))).thenReturn(dto);

        ResponseEntity<MenuItemDTO> response = menuController.addMenuItem(branchId, menuId, sectionId, req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1500.0, response.getBody().getPrice());
    }

    @Test
    @DisplayName("updateMenuItem edita ítem y retorna 200 OK")
    void testUpdateMenuItem() {
        UUID sectionId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UpdateMenuItemRequestDTO req = UpdateMenuItemRequestDTO.builder().price(1800.0).build();
        MenuItemDTO dto = MenuItemDTO.builder().id(itemId).price(1800.0).build();

        when(menuService.updateMenuItem(eq(branchId), eq(menuId), eq(sectionId), eq(itemId), eq(req))).thenReturn(dto);

        ResponseEntity<MenuItemDTO> response = menuController.updateMenuItem(branchId, menuId, sectionId, itemId, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1800.0, response.getBody().getPrice());
    }

    @Test
    @DisplayName("deleteMenuItem aplica baja lógica y retorna 204 No Content")
    void testDeleteMenuItem() {
        UUID sectionId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();

        ResponseEntity<Void> response = menuController.deleteMenuItem(branchId, menuId, sectionId, itemId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(menuService).deleteMenuItem(branchId, menuId, sectionId, itemId);
    }

    @Test
    @DisplayName("updateStock altera outOfStock y retorna 200 OK")
    void testUpdateStock() {
        UUID itemId = UUID.randomUUID();
        UpdateStockRequestDTO req = UpdateStockRequestDTO.builder().outOfStock(true).build();
        MenuItemDTO dto = MenuItemDTO.builder().id(itemId).outOfStock(true).build();

        when(menuService.updateStock(eq(branchId), eq(itemId), eq(req))).thenReturn(dto);

        ResponseEntity<MenuItemDTO> response = menuController.updateStock(branchId, itemId, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getOutOfStock());
    }

    @Test
    @DisplayName("Endpoints comerciales tienen @PreAuthorize('hasAnyRole(\\'BAR\\', \\'ENCARGADO\\')')")
    void testPreAuthorizeAnnotations() throws NoSuchMethodException {
        Method createMenu = MenuController.class.getMethod("createMenu", UUID.class, CreateMenuRequestDTO.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", createMenu.getAnnotation(PreAuthorize.class).value());

        Method updateMenu = MenuController.class.getMethod("updateMenu", UUID.class, UUID.class, UpdateMenuRequestDTO.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", updateMenu.getAnnotation(PreAuthorize.class).value());

        Method deleteMenu = MenuController.class.getMethod("deleteMenu", UUID.class, UUID.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", deleteMenu.getAnnotation(PreAuthorize.class).value());

        Method addSection = MenuController.class.getMethod("addSection", UUID.class, UUID.class, CreateMenuSectionRequestDTO.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", addSection.getAnnotation(PreAuthorize.class).value());

        Method updateSection = MenuController.class.getMethod("updateSection", UUID.class, UUID.class, UUID.class, UpdateMenuSectionRequestDTO.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", updateSection.getAnnotation(PreAuthorize.class).value());

        Method deleteSection = MenuController.class.getMethod("deleteSection", UUID.class, UUID.class, UUID.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", deleteSection.getAnnotation(PreAuthorize.class).value());

        Method addMenuItem = MenuController.class.getMethod("addMenuItem", UUID.class, UUID.class, UUID.class, CreateMenuItemRequestDTO.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", addMenuItem.getAnnotation(PreAuthorize.class).value());

        Method updateMenuItem = MenuController.class.getMethod("updateMenuItem", UUID.class, UUID.class, UUID.class, UUID.class, UpdateMenuItemRequestDTO.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", updateMenuItem.getAnnotation(PreAuthorize.class).value());

        Method deleteMenuItem = MenuController.class.getMethod("deleteMenuItem", UUID.class, UUID.class, UUID.class, UUID.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", deleteMenuItem.getAnnotation(PreAuthorize.class).value());

        Method updateStock = MenuController.class.getMethod("updateStock", UUID.class, UUID.class, UpdateStockRequestDTO.class);
        assertEquals("hasAnyRole('BAR', 'ENCARGADO')", updateStock.getAnnotation(PreAuthorize.class).value());
    }
}
