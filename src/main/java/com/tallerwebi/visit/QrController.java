package com.tallerwebi.visit;

import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.visit.dto.QrCheckInResponseDTO;
import com.tallerwebi.visit.dto.ScanQrRequestDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/qr")
public class QrController {

    private final VisitService visitService;

    @Autowired
    public QrController(VisitService visitService) {
        this.visitService = visitService;
    }

    @PostMapping("/scan")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<QrCheckInResponseDTO> scanQr(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ScanQrRequestDTO request) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        QrCheckInResponseDTO response = visitService.checkInWithQr(request, email);
        return ResponseEntity.ok(response);
    }
}
