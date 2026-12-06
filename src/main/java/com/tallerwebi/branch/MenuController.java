package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/branches/{branchId}")
public class MenuController {

    private final MenuService menuService;

    @Autowired
    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * POST: Crear un nuevo menú para una sucursal específica.
     */
    @PostMapping("/menus")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuDTO> createMenu(
            @PathVariable UUID branchId,
            @Valid @RequestBody CreateMenuRequestDTO request) {
        MenuDTO created = menuService.createMenu(branchId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT: Editar los datos de un menú existente.
     */
    @PutMapping("/menus/{menuId}")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuDTO> updateMenu(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId,
            @Valid @RequestBody UpdateMenuRequestDTO request) {
        MenuDTO updated = menuService.updateMenu(branchId, menuId, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE: Dar de baja un menú existente y desactivar sus ítems asociados de forma segura.
     */
    @DeleteMapping("/menus/{menuId}")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<Void> deleteMenu(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId) {
        menuService.deleteMenu(branchId, menuId);
        return ResponseEntity.noContent().build();
    }

    /**
     * POST: Agregar una sección/categoría visual a un menú específico.
     */
    @PostMapping("/menus/{menuId}/sections")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuSectionDTO> addSection(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId,
            @Valid @RequestBody CreateMenuSectionRequestDTO request) {
        MenuSectionDTO created = menuService.addSection(branchId, menuId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT: Editar una sección existente dentro de un menú.
     */
    @PutMapping("/menus/{menuId}/sections/{sectionId}")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuSectionDTO> updateSection(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId,
            @PathVariable UUID sectionId,
            @Valid @RequestBody UpdateMenuSectionRequestDTO request) {
        MenuSectionDTO updated = menuService.updateSection(branchId, menuId, sectionId, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE: Eliminar una sección validando jerarquía y que sus ítems no tengan reseñas activas.
     */
    @DeleteMapping("/menus/{menuId}/sections/{sectionId}")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<Void> deleteSection(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId,
            @PathVariable UUID sectionId) {
        menuService.deleteSection(branchId, menuId, sectionId);
        return ResponseEntity.noContent().build();
    }

    /**
     * POST: Agregar un ítem gastronómico a una sección específica.
     */
    @PostMapping("/menus/{menuId}/sections/{sectionId}/items")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuItemDTO> addMenuItem(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId,
            @PathVariable UUID sectionId,
            @Valid @RequestBody CreateMenuItemRequestDTO request) {
        MenuItemDTO created = menuService.addMenuItem(branchId, menuId, sectionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT: Editar precio y disponibilidad de un ítem existente dentro de una sección.
     */
    @PutMapping("/menus/{menuId}/sections/{sectionId}/items/{itemId}")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuItemDTO> updateMenuItem(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId,
            @PathVariable UUID sectionId,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdateMenuItemRequestDTO request) {
        MenuItemDTO updated = menuService.updateMenuItem(branchId, menuId, sectionId, itemId, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE: Baja lógica de un ítem para preservar integridad referencial de métricas y reseñas.
     */
    @DeleteMapping("/menus/{menuId}/sections/{sectionId}/items/{itemId}")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId,
            @PathVariable UUID sectionId,
            @PathVariable UUID itemId) {
        menuService.deleteMenuItem(branchId, menuId, sectionId, itemId);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH: Alternar rápidamente disponibilidad de stock de un ítem comercial.
     */
    @PatchMapping("/items/{itemId}/stock")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuItemDTO> updateStock(
            @PathVariable UUID branchId,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdateStockRequestDTO request) {
        MenuItemDTO updated = menuService.updateStock(branchId, itemId, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * GET: Obtener los menús activos y disponibles actualmente para comensales (Guest / Customer).
     */
    @GetMapping("/menus/active")
    public ResponseEntity<List<MenuDTO>> getActiveMenus(@PathVariable UUID branchId) {
        List<MenuDTO> activeMenus = menuService.getActiveMenusByBranch(branchId);
        return ResponseEntity.ok(activeMenus);
    }

    /**
     * GET: Obtener el menú activo principal/actualmente disponible.
     */
    @GetMapping("/menus/current")
    public ResponseEntity<MenuDTO> getCurrentlyActiveMenu(@PathVariable UUID branchId) {
        MenuDTO currentMenu = menuService.getCurrentlyActiveMenu(branchId);
        return ResponseEntity.ok(currentMenu);
    }

    /**
     * GET: Obtener todos los menús de la sucursal (para administración comercial).
     */
    @GetMapping("/menus")
    public ResponseEntity<List<MenuDTO>> getAllMenus(@PathVariable UUID branchId) {
        List<MenuDTO> menus = menuService.getMenusByBranch(branchId);
        return ResponseEntity.ok(menus);
    }

    /**
     * GET: Obtener un menú específico por ID.
     */
    @GetMapping("/menus/{menuId}")
    public ResponseEntity<MenuDTO> getMenuById(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId) {
        MenuDTO menu = menuService.getMenuById(menuId);
        return ResponseEntity.ok(menu);
    }
}
