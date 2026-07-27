package com.tallerwebi.visita;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de Visitas.
 */
@RestController
@RequestMapping("/api/v1/visitas")
public class VisitaController {

    private final ServicioVisita servicioVisita;

    @Autowired
    public VisitaController(ServicioVisita servicioVisita) {
        this.servicioVisita = servicioVisita;
    }

    /**
     * Lista todas las visitas.
     */
    @GetMapping
    public ResponseEntity<List<Visita>> listarVisitas() {
        return ResponseEntity.ok(servicioVisita.listarTodas());
    }

    /**
     * Busca una visita por su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarVisita(@PathVariable Long id) {
        Visita visita = servicioVisita.buscarPorId(id);
        if (visita == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(visita);
    }

    /**
     * Registra una nueva visita.
     */
    @PostMapping
    public ResponseEntity<?> registrarVisita(@RequestBody Visita visita) {
        try {
            Visita registrada = servicioVisita.registrarVisita(visita);
            return ResponseEntity.status(HttpStatus.CREATED).body(registrada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    /**
     * Modifica una visita existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> modificarVisita(@PathVariable Long id,
                                              @RequestBody Visita visita) {
        try {
            Visita modificada = servicioVisita.modificarVisita(id, visita);
            return ResponseEntity.ok(modificada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    /**
     * Elimina una visita.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarVisita(@PathVariable Long id) {
        try {
            servicioVisita.eliminarVisita(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String mensaje) {}
}
