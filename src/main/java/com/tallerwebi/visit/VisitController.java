package com.tallerwebi.visit;

import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.VisitRequestDTO;
import com.tallerwebi.visit.dto.VisitResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/visits")
public class VisitController {

    private final VisitService visitService;

    @Autowired
    public VisitController(VisitService visitService) {
        this.visitService = visitService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<VisitResponseDTO> recordVisit(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody VisitRequestDTO request) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        VisitResponseDTO recorded = visitService.recordVisit(request, email);
        return ResponseEntity.status(HttpStatus.CREATED).body(recorded);
    }

    @GetMapping
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<List<VisitResponseDTO>> getVisits(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        List<VisitResponseDTO> list = visitService.getCustomerVisits(email);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<QrCheckInResponseDTO> getActiveVisit(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID branchId) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        QrCheckInResponseDTO active = visitService.getActiveVisit(email, branchId);
        if (active == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(active);
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('CLIENTE', 'BAR', 'ENCARGADO')")
    public ResponseEntity<QrCheckInResponseDTO> completeVisit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        QrCheckInResponseDTO completed = visitService.completeVisit(id, email);
        return ResponseEntity.ok(completed);
    }
}
