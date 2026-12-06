package com.tallerwebi.reservation;

import com.tallerwebi.reservation.dto.ReservationRequestDTO;
import com.tallerwebi.reservation.dto.ReservationResponseDTO;
import com.tallerwebi.reservation.dto.UpdateReservationStatusRequestDTO;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ReservationController {

    private final ReservationService reservationService;

    @Autowired
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/reservations")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<ReservationResponseDTO> createReservation(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ReservationRequestDTO request) {
        String email = requireEmail(jwt);
        ReservationResponseDTO created = reservationService.createReservation(request, email);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/reservations")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<List<ReservationResponseDTO>> getReservations(@AuthenticationPrincipal Jwt jwt) {
        String email = requireEmail(jwt);
        List<ReservationResponseDTO> list = reservationService.getCustomerReservations(email);
        return ResponseEntity.ok(list);
    }

    /**
     * Reservation detail. Only the titular customer, the brand owner or the branch manager can read it.
     */
    @GetMapping("/reservations/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'BAR', 'ENCARGADO')")
    public ResponseEntity<ReservationResponseDTO> getReservationById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        String email = requireEmail(jwt);
        return ResponseEntity.ok(reservationService.getReservationById(id, email));
    }

    /**
     * Branch reservation agenda for owner / manager, optionally filtered by day and status.
     */
    @GetMapping("/branches/{branchId}/reservations")
    @PreAuthorize("hasAnyRole('BAR', 'ENCARGADO')")
    public ResponseEntity<List<ReservationResponseDTO>> getBranchReservations(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) ReservationStatus status) {
        String email = requireEmail(jwt);
        return ResponseEntity.ok(reservationService.getBranchReservations(branchId, date, status, email));
    }

    @PatchMapping("/reservations/{id}/status")
    @PreAuthorize("hasAnyRole('CLIENTE', 'BAR', 'ENCARGADO')")
    public ResponseEntity<ReservationResponseDTO> updateReservationStatus(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateReservationStatusRequestDTO request) {
        String email = requireEmail(jwt);
        ReservationStatus newStatus = request.parseStatus();
        ReservationResponseDTO updated = reservationService.updateReservationStatus(id, newStatus, email);
        return ResponseEntity.ok(updated);
    }

    private String requireEmail(Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("email") == null || jwt.getClaimAsString("email").isBlank()) {
            throw new UnauthenticatedException("Usuario no autenticado o token inválido");
        }
        return jwt.getClaimAsString("email");
    }
}
