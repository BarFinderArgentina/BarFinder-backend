package com.tallerwebi.auth;

import com.tallerwebi.auth.dto.CambiarPasswordRequestDTO;
import com.tallerwebi.auth.dto.ConfirmacionCuentaRequestDTO;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.ReenvioCodigoRequestDTO;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.usuario.ServicioUsuario;
import com.tallerwebi.usuario.dto.UsuarioResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para flujos de Autenticación y Registro público.
 *
 * <p>Reemplaza los antiguos {@code ControladorRegistro} y {@code ControladorVerificacion} MVC.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final ServicioUsuario servicioUsuario;
    private final ServicioAutenticacion servicioAutenticacion;

    @Autowired
    public AuthController(ServicioUsuario servicioUsuario, ServicioAutenticacion servicioAutenticacion) {
        this.servicioUsuario = servicioUsuario;
        this.servicioAutenticacion = servicioAutenticacion;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {
        try {
            LoginResponseDTO respuesta = servicioUsuario.login(request);
            return ResponseEntity.ok(respuesta);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/registrar/cliente")
    public ResponseEntity<?> registrarCliente(@RequestBody RegistroUsuarioRequestDTO request) {
        try {
            UsuarioResponseDTO creado = servicioUsuario.registrarCliente(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/registrar/bar")
    public ResponseEntity<?> registrarDuenoBar(@RequestBody RegistroUsuarioRequestDTO request) {
        try {
            UsuarioResponseDTO creado = servicioUsuario.registrarDueno(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/registrar/encargado")
    public ResponseEntity<?> registrarEncargado(@RequestBody RegistroUsuarioRequestDTO request) {
        try {
            UsuarioResponseDTO creado = servicioUsuario.registrarEncargado(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/verificar")
    public ResponseEntity<?> confirmarCuenta(@RequestBody ConfirmacionCuentaRequestDTO request) {
        try {
            servicioAutenticacion.confirmarCuenta(request.getEmail(), request.getCodigo());
            return ResponseEntity.ok(new MensajeResponseDTO("Cuenta verificada exitosamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/reenviar-codigo")
    public ResponseEntity<?> reenviarCodigo(@RequestBody ReenvioCodigoRequestDTO request) {
        try {
            servicioAutenticacion.reenviarCodigoValidacion(request.getEmail());
            return ResponseEntity.ok(new MensajeResponseDTO("Código de verificación reenviado exitosamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/cambiar-password")
    public ResponseEntity<?> cambiarPassword(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody CambiarPasswordRequestDTO request) {
        try {
            String accessToken = authHeader != null && authHeader.startsWith("Bearer ")
                    ? authHeader.substring(7)
                    : null;
            servicioAutenticacion.cambiarPassword(accessToken, request.getPasswordActual(), request.getNuevaPassword());
            return ResponseEntity.ok(new MensajeResponseDTO("Contraseña actualizada exitosamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String mensaje) {}
    private record MensajeResponseDTO(String mensaje) {}
}
