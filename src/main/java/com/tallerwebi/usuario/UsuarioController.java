package com.tallerwebi.usuario;

import com.tallerwebi.usuario.dto.ActualizarPerfilRequestDTO;
import com.tallerwebi.usuario.dto.UsuarioResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para operaciones del perfil de Usuario.
 */
@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final ServicioUsuario servicioUsuario;

    @Autowired
    public UsuarioController(ServicioUsuario servicioUsuario) {
        this.servicioUsuario = servicioUsuario;
    }

    /**
     * Devuelve el perfil completo del usuario autenticado vía JWT.
     */
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> obtenerMiPerfil(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        UsuarioResponseDTO perfil = servicioUsuario.obtenerPerfilPorEmail(email);
        return ResponseEntity.ok(perfil);
    }

    /**
     * Actualiza la información del perfil del usuario autenticado.
     */
    @PutMapping("/me")
    public ResponseEntity<?> actualizarMiPerfil(@AuthenticationPrincipal Jwt jwt, @RequestBody ActualizarPerfilRequestDTO datos) {
        try {
            String email = jwt != null ? jwt.getClaimAsString("email") : null;
            UsuarioResponseDTO actualizado = servicioUsuario.actualizarPerfil(email, datos);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String mensaje) {}
}
