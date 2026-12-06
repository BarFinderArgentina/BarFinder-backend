package com.tallerwebi.user;

import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for User profile endpoints.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Returns profile of current authenticated user via JWT.
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponseDTO> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        UserResponseDTO profile = userService.getProfileByEmail(email);
        return ResponseEntity.ok(profile);
    }

    /**
     * Updates profile info of current authenticated user.
     */
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponseDTO> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateProfileRequestDTO data) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        UserResponseDTO updated = userService.updateProfile(email, data);
        return ResponseEntity.ok(updated);
    }

    /**
     * Logically deletes and anonymizes the account of the current authenticated user,
     * applying role-specific business rules and revoking the identity in AWS Cognito.
     */
    @DeleteMapping("/me")
    @PreAuthorize("hasAnyRole('CLIENTE', 'BAR', 'ENCARGADO')")
    public ResponseEntity<Void> deleteMyAccount(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        userService.deleteCurrentUser(email);
        return ResponseEntity.noContent().build();
    }
}
