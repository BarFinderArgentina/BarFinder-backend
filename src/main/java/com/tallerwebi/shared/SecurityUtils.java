package com.tallerwebi.shared;

import com.tallerwebi.user.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * DevSecOps security utility for identity validation and Anti-IDOR ownership checks.
 */
public final class SecurityUtils {

    private SecurityUtils() {}

    /**
     * Extracts the Cognito 'sub' claim from the currently authenticated Jwt in SecurityContext.
     * Returns null if unauthenticated or principal is not a Jwt.
     */
    public static String getCurrentUserSub() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getSubject();
        }
        return null;
    }

    /**
     * Anti-IDOR comparison helper.
     * Evaluates ownership strictly:
     * 1. Same instance check (memory equality).
     * 2. If both entities have database UUIDs, ID comparison is definitive (blocks cross-user IDOR).
     * 3. If Cognito 'sub' is present, compares against targetUser.cognitoId.
     * 4. Fallback to verified email when database IDs are not both assigned (e.g. unpersisted test fixtures).
     */
    public static boolean isSameUser(User targetUser, User authenticatedUser, String currentSub, String email) {
        if (targetUser == null || Boolean.TRUE.equals(targetUser.getDeleted())) {
            return false;
        }
        if (authenticatedUser != null && Boolean.TRUE.equals(authenticatedUser.getDeleted())) {
            return false;
        }
        // 1. Same instance in memory
        if (authenticatedUser != null && targetUser == authenticatedUser) {
            return true;
        }
        // 2. Database ID comparison (when both entities have IDs)
        if (authenticatedUser != null && targetUser.getId() != null && authenticatedUser.getId() != null) {
            return targetUser.getId().equals(authenticatedUser.getId());
        }
        // 3. Cognito 'sub' comparison
        if (currentSub != null && !currentSub.isBlank()
                && targetUser.getCognitoId() != null && !targetUser.getCognitoId().isBlank()) {
            return targetUser.getCognitoId().equals(currentSub);
        }
        if (authenticatedUser != null && authenticatedUser.getCognitoId() != null && !authenticatedUser.getCognitoId().isBlank()
                && targetUser.getCognitoId() != null && !targetUser.getCognitoId().isBlank()) {
            return targetUser.getCognitoId().equals(authenticatedUser.getCognitoId());
        }
        // 4. Fallback to email when database IDs are not both present
        if (email != null && targetUser.getEmail() != null) {
            return targetUser.getEmail().equalsIgnoreCase(email);
        }
        if (authenticatedUser != null && authenticatedUser.getEmail() != null && targetUser.getEmail() != null) {
            return targetUser.getEmail().equalsIgnoreCase(authenticatedUser.getEmail());
        }
        return false;
    }

    /**
     * Validates that if a Jwt is active in the SecurityContext, its 'sub' claim matches
     * the target user's registered cognitoId. Throws AccessDeniedException if mismatched.
     */
    public static void assertUserMatchesCurrentSub(User user) {
        if (user == null) {
            return;
        }
        if (Boolean.TRUE.equals(user.getDeleted())) {
            throw new AccessDeniedException("Access denied: User account has been deleted.");
        }
        String currentSub = getCurrentUserSub();
        if (currentSub != null && !currentSub.isBlank()
                && user.getCognitoId() != null && !user.getCognitoId().isBlank()) {
            if (!user.getCognitoId().equals(currentSub)) {
                throw new AccessDeniedException("Access denied: Token subject does not match user identity.");
            }
        }
    }
}
