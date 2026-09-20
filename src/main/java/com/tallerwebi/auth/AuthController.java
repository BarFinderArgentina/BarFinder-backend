package com.tallerwebi.auth;

import com.tallerwebi.auth.dto.CambiarPasswordRequestDTO;
import com.tallerwebi.auth.dto.ConfirmacionCuentaRequestDTO;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.ReenvioCodigoRequestDTO;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.user.UserService;
import com.tallerwebi.user.dto.UserResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Authentication and Registration endpoints.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    private final ServicioAutenticacion servicioAutenticacion;

    @Autowired
    public AuthController(UserService userService, ServicioAutenticacion servicioAutenticacion) {
        this.userService = userService;
        this.servicioAutenticacion = servicioAutenticacion;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {
        try {
            LoginResponseDTO response = userService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/registrar/cliente")
    public ResponseEntity<?> registerCustomer(@RequestBody RegistroUsuarioRequestDTO request) {
        try {
            UserResponseDTO created = userService.registerCustomer(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/registrar/bar")
    public ResponseEntity<?> registerOwner(@RequestBody RegistroUsuarioRequestDTO request) {
        try {
            UserResponseDTO created = userService.registerOwner(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/registrar/encargado")
    public ResponseEntity<?> registerManager(@RequestBody RegistroUsuarioRequestDTO request) {
        try {
            UserResponseDTO created = userService.registerManager(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/verificar")
    public ResponseEntity<?> confirmAccount(@RequestBody ConfirmacionCuentaRequestDTO request) {
        try {
            servicioAutenticacion.confirmarCuenta(request.getEmail(), request.getCodigo());
            return ResponseEntity.ok(new MessageResponseDTO("Account verified successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/reenviar-codigo")
    public ResponseEntity<?> resendCode(@RequestBody ReenvioCodigoRequestDTO request) {
        try {
            servicioAutenticacion.reenviarCodigoValidacion(request.getEmail());
            return ResponseEntity.ok(new MessageResponseDTO("Verification code resent successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/cambiar-password")
    public ResponseEntity<?> changePassword(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody CambiarPasswordRequestDTO request) {
        try {
            String accessToken = authHeader != null && authHeader.startsWith("Bearer ")
                    ? authHeader.substring(7)
                    : null;
            servicioAutenticacion.cambiarPassword(accessToken, request.getPasswordActual(), request.getNuevaPassword());
            return ResponseEntity.ok(new MessageResponseDTO("Password updated successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String message) {}
    private record MessageResponseDTO(String message) {}
}
