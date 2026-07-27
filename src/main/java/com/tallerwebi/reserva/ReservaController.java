package com.tallerwebi.reserva;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de Reservas.
 */
@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ServicioReserva servicioReserva;

    @Autowired
    public ReservaController(ServicioReserva servicioReserva) {
        this.servicioReserva = servicioReserva;
    }

    /**
     * Lista todas las reservas.
     */
    @GetMapping
    public ResponseEntity<List<Reserva>> listarReservas() {
        return ResponseEntity.ok(servicioReserva.listarTodas());
    }

    /**
     * Busca una reserva por su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarReserva(@PathVariable Long id) {
        Reserva reserva = servicioReserva.buscarPorId(id);
        if (reserva == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(reserva);
    }

    /**
     * Crea una nueva reserva.
     */
    @PostMapping
    public ResponseEntity<?> crearReserva(@RequestBody Reserva reserva,
                                          @AuthenticationPrincipal Jwt jwt) {
        try {
            Reserva creada = servicioReserva.crearReserva(reserva);
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    /**
     * Modifica una reserva existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> modificarReserva(@PathVariable Long id,
                                               @RequestBody Reserva reserva) {
        try {
            Reserva modificada = servicioReserva.modificarReserva(id, reserva);
            return ResponseEntity.ok(modificada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    /**
     * Cancela (elimina) una reserva.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelarReserva(@PathVariable Long id) {
        try {
            servicioReserva.cancelarReserva(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String mensaje) {}
}
