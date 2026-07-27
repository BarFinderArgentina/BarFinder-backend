package com.tallerwebi.visita;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de Puntuaciones.
 */
@RestController
@RequestMapping("/api/v1/puntuaciones")
public class PuntuacionController {

    private final ServicioPuntuacion servicioPuntuacion;

    @Autowired
    public PuntuacionController(ServicioPuntuacion servicioPuntuacion) {
        this.servicioPuntuacion = servicioPuntuacion;
    }

    /**
     * Lista todas las puntuaciones.
     */
    @GetMapping
    public ResponseEntity<List<Puntuacion>> listarPuntuaciones() {
        return ResponseEntity.ok(servicioPuntuacion.listarTodas());
    }

    /**
     * Busca una puntuacion por su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPuntuacion(@PathVariable Long id) {
        Puntuacion puntuacion = servicioPuntuacion.buscarPorId(id);
        if (puntuacion == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(puntuacion);
    }

    /**
     * Registra una nueva puntuacion.
     */
    @PostMapping
    public ResponseEntity<?> registrarPuntuacion(@RequestBody Puntuacion puntuacion) {
        try {
            Puntuacion registrada = servicioPuntuacion.registrarPuntuacion(puntuacion);
            return ResponseEntity.status(HttpStatus.CREATED).body(registrada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    /**
     * Modifica una puntuacion existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> modificarPuntuacion(@PathVariable Long id,
                                                  @RequestBody Puntuacion puntuacion) {
        try {
            Puntuacion modificada = servicioPuntuacion.modificarPuntuacion(id, puntuacion);
            return ResponseEntity.ok(modificada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    /**
     * Elimina una puntuacion.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarPuntuacion(@PathVariable Long id) {
        try {
            servicioPuntuacion.eliminarPuntuacion(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String mensaje) {}
}
