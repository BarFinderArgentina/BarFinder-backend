package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/branches")
public class BranchController {

    private final BranchService branchService;

    @Autowired
    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @PostMapping
    public ResponseEntity<BranchResponseDTO> createBranch(@AuthenticationPrincipal Jwt jwt, @RequestBody BranchRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BranchResponseDTO response = branchService.createBranch(request, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<BranchResponseDTO>> getBranches(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        List<BranchResponseDTO> response = branchService.getBranches(email);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BranchResponseDTO> editBranch(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody BranchRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BranchResponseDTO response = branchService.editBranch(id, request, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/menu")
    public ResponseEntity<List<MenuItemResponseDTO>> getMenu(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        if (email != null) {
            try {
                List<MenuItemResponseDTO> editingMenu = branchService.getMenuForEditing(id, email);
                if (editingMenu != null) {
                    return ResponseEntity.ok(editingMenu);
                }
            } catch (Exception ignored) {
                // Si el usuario autenticado no es el dueño (ej. cliente), recurre al menú real de la sucursal
            }
        }
        List<MenuItemResponseDTO> menu = branchService.getBranchMenu(id);
        return ResponseEntity.ok(menu);
    }

    /**
     * @deprecated Legacy single-item search endpoint. Use POST /api/v1/search instead.
     */
    @Deprecated
    @GetMapping({"/search", "/search-by-item", "/buscar-por-item"})
    public ResponseEntity<List<ItemSearchResultDTO>> searchProducts(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "query", required = false) String query) {
        String searchTerm = (q != null && !q.isBlank()) ? q : query;
        List<ItemSearchResultDTO> results = branchService.searchByProductOrderedByRating(searchTerm);
        return ResponseEntity.ok(results);
    }
}
