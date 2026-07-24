package com.tallerwebi.usuario;

import com.tallerwebi.usuario.dto.UsuarioResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        String email = jwt.getClaimAsString("email");
        UsuarioResponseDTO perfil = servicioUsuario.obtenerPerfilPorEmail(email);
        return ResponseEntity.ok(perfil);
    }
}
