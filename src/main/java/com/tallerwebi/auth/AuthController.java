package com.tallerwebi.auth;

import com.tallerwebi.auth.dto.AccountConfirmationRequestDTO;
import com.tallerwebi.auth.dto.ChangePasswordRequestDTO;
import com.tallerwebi.auth.dto.ForgotPasswordRequestDTO;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.LogoutRequestDTO;
import com.tallerwebi.auth.dto.ResendCodeRequestDTO;
import com.tallerwebi.auth.dto.ResetPasswordRequestDTO;
import com.tallerwebi.auth.dto.UserRegistrationRequestDTO;
import com.tallerwebi.user.UserService;
import com.tallerwebi.user.dto.UserResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Authentication and Registration endpoints under /api/v1/auth.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @Autowired
    public AuthController(UserService userService,
                          AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/login")
    @PreAuthorize("permitAll()")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        LoginResponseDTO response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/customer")
    @PreAuthorize("permitAll()")
    public ResponseEntity<UserResponseDTO> registerCustomer(@Valid @RequestBody UserRegistrationRequestDTO request) {
        UserResponseDTO created = userService.registerCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/register/owner")
    @PreAuthorize("permitAll()")
    public ResponseEntity<UserResponseDTO> registerOwner(@Valid @RequestBody UserRegistrationRequestDTO request) {
        UserResponseDTO created = userService.registerOwner(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/register/manager")
    @PreAuthorize("permitAll()")
    public ResponseEntity<UserResponseDTO> registerManager(@Valid @RequestBody UserRegistrationRequestDTO request) {
        UserResponseDTO created = userService.registerManager(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/verify")
    @PreAuthorize("permitAll()")
    public ResponseEntity<MessageResponseDTO> confirmAccount(@Valid @RequestBody AccountConfirmationRequestDTO request) {
        authService.confirmAccount(request.getEmail(), request.getCode());
        return ResponseEntity.ok(new MessageResponseDTO("Account verified successfully."));
    }

    @PostMapping("/resend-code")
    @PreAuthorize("permitAll()")
    public ResponseEntity<MessageResponseDTO> resendCode(@Valid @RequestBody ResendCodeRequestDTO request) {
        authService.resendVerificationCode(request.getEmail());
        return ResponseEntity.ok(new MessageResponseDTO("Verification code resent successfully."));
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MessageResponseDTO> changePassword(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody ChangePasswordRequestDTO request) {
        String accessToken = authHeader != null && authHeader.startsWith("Bearer ")
                ? authHeader.substring(7)
                : null;
        authService.changePassword(accessToken, request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok(new MessageResponseDTO("Password updated successfully."));
    }

    @PostMapping("/forgot-password")
    @PreAuthorize("permitAll()")
    public ResponseEntity<MessageResponseDTO> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(new MessageResponseDTO("If the email is registered, a password reset link has been sent."));
    }

    @PostMapping("/reset-password")
    @PreAuthorize("permitAll()")
    public ResponseEntity<MessageResponseDTO> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        authService.confirmForgotPassword(request.getEmail(), request.getCode(), request.getNewPassword());
        return ResponseEntity.ok(new MessageResponseDTO("Password reset successfully."));
    }

    @PostMapping("/sync-federated")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponseDTO> syncFederated() {
        UserResponseDTO profile = authService.syncFederatedUser();
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MessageResponseDTO> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) LogoutRequestDTO request) {
        String accessToken = (request != null && request.getAccessToken() != null && !request.getAccessToken().isBlank())
                ? request.getAccessToken().trim()
                : (authHeader != null && authHeader.startsWith("Bearer ") ? authHeader.substring(7) : null);
        authService.logout(accessToken);
        return ResponseEntity.ok(new MessageResponseDTO("Logout successful."));
    }

    public record MessageResponseDTO(String message) {}
}
