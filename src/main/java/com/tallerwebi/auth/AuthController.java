package com.tallerwebi.auth;

import com.tallerwebi.auth.dto.AccountConfirmationRequestDTO;
import com.tallerwebi.auth.dto.ChangePasswordRequestDTO;
import com.tallerwebi.auth.dto.ForgotPasswordRequestDTO;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.ResendCodeRequestDTO;
import com.tallerwebi.auth.dto.ResetPasswordRequestDTO;
import com.tallerwebi.auth.dto.UserRegistrationRequestDTO;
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
@RequestMapping({"/api/v1/auth", "/api/auth"})
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    @Autowired
    public AuthController(UserService userService,
                          AuthService authService,
                          PasswordResetService passwordResetService) {
        this.userService = userService;
        this.authService = authService;
        this.passwordResetService = passwordResetService;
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

    @PostMapping({"/registrar/cliente", "/register/customer"})
    public ResponseEntity<?> registerCustomer(@RequestBody UserRegistrationRequestDTO request) {
        try {
            UserResponseDTO created = userService.registerCustomer(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping({"/registrar/bar", "/register/owner"})
    public ResponseEntity<?> registerOwner(@RequestBody UserRegistrationRequestDTO request) {
        try {
            UserResponseDTO created = userService.registerOwner(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping({"/registrar/encargado", "/register/manager"})
    public ResponseEntity<?> registerManager(@RequestBody UserRegistrationRequestDTO request) {
        try {
            UserResponseDTO created = userService.registerManager(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping({"/verificar", "/verify", "/confirm-account"})
    public ResponseEntity<?> confirmAccount(@RequestBody AccountConfirmationRequestDTO request) {
        try {
            authService.confirmAccount(request.getEmail(), request.getCode());
            return ResponseEntity.ok(new MessageResponseDTO("Account verified successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping({"/reenviar-codigo", "/resend-code"})
    public ResponseEntity<?> resendCode(@RequestBody ResendCodeRequestDTO request) {
        try {
            authService.resendVerificationCode(request.getEmail());
            return ResponseEntity.ok(new MessageResponseDTO("Verification code resent successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping({"/cambiar-password", "/change-password"})
    public ResponseEntity<?> changePassword(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody ChangePasswordRequestDTO request) {
        try {
            String accessToken = authHeader != null && authHeader.startsWith("Bearer ")
                    ? authHeader.substring(7)
                    : null;
            authService.changePassword(accessToken, request.getCurrentPassword(), request.getNewPassword());
            return ResponseEntity.ok(new MessageResponseDTO("Password updated successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping({"/forgot-password", "/olvide-password"})
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        passwordResetService.createPasswordResetTokenForUser(request.getEmail());
        return ResponseEntity.ok(new MessageResponseDTO("If the email is registered, a password reset link has been sent."));
    }

    @PostMapping({"/reset-password", "/restablecer-password"})
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        try {
            passwordResetService.resetPassword(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok(new MessageResponseDTO("Password reset successfully."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    @PostMapping("/sync-federated")
    public ResponseEntity<?> syncFederated() {
        try {
            UserResponseDTO profile = authService.syncFederatedUser();
            return ResponseEntity.ok(profile);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponseDTO(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Error al sincronizar usuario federado: " + e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            String accessToken = authHeader != null && authHeader.startsWith("Bearer ")
                    ? authHeader.substring(7)
                    : null;
            authService.logout(accessToken);
            return ResponseEntity.ok(new MessageResponseDTO("Logout successful."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String message) {}
    private record MessageResponseDTO(String message) {}
}
