package com.tallerwebi.reservation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<Reservation> createReservation(@AuthenticationPrincipal Jwt jwt, @RequestBody Reservation reservation) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        Reservation created = reservationService.createReservation(reservation, email);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getReservations(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        List<Reservation> list = reservationService.getCustomerReservations(email);
        return ResponseEntity.ok(list);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<com.tallerwebi.reservation.dto.ReservationResponseDTO> updateReservationStatus(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @jakarta.validation.Valid @RequestBody com.tallerwebi.reservation.dto.UpdateReservationStatusRequestDTO request) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new com.tallerwebi.shared.exception.UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        String email = jwt.getClaimAsString("email");
        ReservationStatus newStatus = request.parseStatus();
        com.tallerwebi.reservation.dto.ReservationResponseDTO updated = reservationService.updateReservationStatus(id, newStatus, email);
        return ResponseEntity.ok(updated);
    }
}
