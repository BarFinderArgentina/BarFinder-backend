package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.AssignManagerRequestDTO;
import com.tallerwebi.branch.dto.BranchRequestDTO;
import com.tallerwebi.branch.dto.BranchResponseDTO;
import com.tallerwebi.branch.dto.PublicBranchResponseDTO;
import com.tallerwebi.branch.dto.ScheduleResponseDTO;
import com.tallerwebi.branch.dto.UpdateBranchSchedulesRequestDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<BranchResponseDTO> createBranch(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BranchRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BranchResponseDTO response = branchService.createBranch(request, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<List<BranchResponseDTO>> getBranches(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        List<BranchResponseDTO> response = branchService.getBranches(email);
        return ResponseEntity.ok(response);
    }

    /**
     * Public branch profile (no qrToken, no managerEmail). Declared as a single-segment public route in SecurityConfig;
     * the list endpoint {@code GET /api/v1/branches} above stays restricted to BAR owners.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PublicBranchResponseDTO> getPublicBranch(@PathVariable UUID id) {
        return ResponseEntity.ok(branchService.getPublicBranchById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<BranchResponseDTO> editBranch(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody BranchRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BranchResponseDTO response = branchService.editBranch(id, request, email);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<Void> deleteBranch(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        branchService.deleteBranch(id, email);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/manager")
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<BranchResponseDTO> assignManager(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody AssignManagerRequestDTO request) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        BranchResponseDTO response = branchService.assignManager(id, request, email);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/manager")
    @PreAuthorize("hasRole('BAR')")
    public ResponseEntity<Void> removeManager(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        branchService.removeManager(id, email);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{branchId}/schedules")
    public ResponseEntity<List<ScheduleResponseDTO>> getSchedules(@PathVariable UUID branchId) {
        return ResponseEntity.ok(branchService.getSchedules(branchId));
    }

    @PutMapping("/{branchId}/schedules")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<List<ScheduleResponseDTO>> updateSchedules(
            @PathVariable UUID branchId,
            @Valid @RequestBody UpdateBranchSchedulesRequestDTO request) {
        return ResponseEntity.ok(branchService.updateSchedules(branchId, request));
    }
}
