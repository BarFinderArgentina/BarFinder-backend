package com.tallerwebi.visit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/visits")
public class VisitController {

    private final VisitService visitService;

    @Autowired
    public VisitController(VisitService visitService) {
        this.visitService = visitService;
    }

    @PostMapping
    public ResponseEntity<Visit> recordVisit(@AuthenticationPrincipal Jwt jwt, @RequestBody Visit visit) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        Visit recorded = visitService.recordVisit(visit, email);
        return ResponseEntity.ok(recorded);
    }

    @GetMapping
    public ResponseEntity<List<Visit>> getVisits(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        List<Visit> list = visitService.getCustomerVisits(email);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/active")
    public ResponseEntity<com.tallerwebi.visit.dto.QrCheckInResponseDTO> getActiveVisit(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) java.util.UUID branchId) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        com.tallerwebi.visit.dto.QrCheckInResponseDTO active = visitService.getActiveVisit(email, branchId);
        if (active == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(active);
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<com.tallerwebi.visit.dto.QrCheckInResponseDTO> completeVisit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable java.util.UUID id) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        com.tallerwebi.visit.dto.QrCheckInResponseDTO completed = visitService.completeVisit(id, email);
        return ResponseEntity.ok(completed);
    }
}
