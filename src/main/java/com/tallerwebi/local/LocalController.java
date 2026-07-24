package com.tallerwebi.local;

import com.tallerwebi.local.dto.LocalRequestDTO;
import com.tallerwebi.local.dto.LocalResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la gestión del Local Matriz.
 * Reemplaza el antiguo ControladorLocal MVC.
 */
@RestController
@RequestMapping("/api/v1/locales")
public class LocalController {

    private final ServicioLocal servicioLocal;

    @Autowired
    public LocalController(ServicioLocal servicioLocal) {
        this.servicioLocal = servicioLocal;
    }

    /**
     * Obtiene el Local Matriz del Dueño autenticado.
     */
    @GetMapping("/mi-local")
    public ResponseEntity<?> obtenerMiLocal(@AuthenticationPrincipal Jwt jwt) {
        try {
            String emailDueno = jwt.getClaimAsString("email");
            LocalResponseDTO local = servicioLocal.obtenerLocalPorDueno(emailDueno);
            if (local == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponseDTO("No tenés ningún local registrado aún."));
            }
            return ResponseEntity.ok(local);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    /**
     * Registra / vincula el Local Matriz al Dueño autenticado.
     */
    @PostMapping
    public ResponseEntity<?> crearLocal(@RequestBody LocalRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        try {
            String emailDueno = jwt.getClaimAsString("email");
            LocalResponseDTO creado = servicioLocal.vincularLocalADueno(request, emailDueno);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String mensaje) {}
}
