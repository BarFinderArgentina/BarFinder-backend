package com.tallerwebi.reservation;

import com.tallerwebi.reservation.dto.ReservationRequestDTO;
import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.reservation.dto.UpdateReservationStatusRequestDTO;
import com.tallerwebi.shared.exception.UnauthenticatedException;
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
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @Autowired
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<ReservationResponseDTO> createReservation(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ReservationRequestDTO request) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        ReservationResponseDTO created = reservationService.createReservation(request, email);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<List<ReservationResponseDTO>> getReservations(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        List<ReservationResponseDTO> list = reservationService.getCustomerReservations(email);
        return ResponseEntity.ok(list);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('CLIENTE', 'BAR', 'ENCARGADO')")
    public ResponseEntity<ReservationResponseDTO> updateReservationStatus(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateReservationStatusRequestDTO request) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        ReservationStatus newStatus = request.parseStatus();
        ReservationResponseDTO updated = reservationService.updateReservationStatus(id, newStatus, email);
        return ResponseEntity.ok(updated);
    }
}
