package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.CreateMenuRequestDTO;
import com.tallerwebi.branch.dto.CreateMenuSectionRequestDTO;
import com.tallerwebi.branch.dto.MenuDTO;
import com.tallerwebi.branch.dto.MenuSectionDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/branches/{branchId}/menus")
public class MenuController {

    private final MenuService menuService;

    @Autowired
    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * a) POST: Crear un nuevo menú para una sucursal específica.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuDTO> createMenu(
            @PathVariable UUID branchId,
            @Valid @RequestBody CreateMenuRequestDTO request) {
        MenuDTO created = menuService.createMenu(branchId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * b) POST: Agregar una sección/categoría visual a un menú específico.
     */
    @PostMapping("/{menuId}/sections")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<MenuSectionDTO> addSection(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId,
            @Valid @RequestBody CreateMenuSectionRequestDTO request) {
        MenuSectionDTO created = menuService.addSection(branchId, menuId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * c) GET: Obtener los menús activos y disponibles actualmente para comensales (Guest / Customer).
     */
    @GetMapping("/active")
    public ResponseEntity<List<MenuDTO>> getActiveMenus(@PathVariable UUID branchId) {
        List<MenuDTO> activeMenus = menuService.getActiveMenusByBranch(branchId);
        return ResponseEntity.ok(activeMenus);
    }

    /**
     * GET: Obtener el menú activo principal/actualmente disponible.
     */
    @GetMapping("/current")
    public ResponseEntity<MenuDTO> getCurrentlyActiveMenu(@PathVariable UUID branchId) {
        MenuDTO currentMenu = menuService.getCurrentlyActiveMenu(branchId);
        return ResponseEntity.ok(currentMenu);
    }

    /**
     * GET: Obtener todos los menús de la sucursal (para administración comercial).
     */
    @GetMapping
    public ResponseEntity<List<MenuDTO>> getAllMenus(@PathVariable UUID branchId) {
        List<MenuDTO> menus = menuService.getMenusByBranch(branchId);
        return ResponseEntity.ok(menus);
    }

    /**
     * GET: Obtener un menú específico por ID.
     */
    @GetMapping("/{menuId}")
    public ResponseEntity<MenuDTO> getMenuById(
            @PathVariable UUID branchId,
            @PathVariable UUID menuId) {
        MenuDTO menu = menuService.getMenuById(menuId);
        return ResponseEntity.ok(menu);
    }
}
