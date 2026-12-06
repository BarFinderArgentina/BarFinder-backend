package com.tallerwebi.auth;

import com.tallerwebi.user.dto.UserResponseDTO;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;

/**
 * Authentication service contract for AWS Cognito and identity management.
 */
public interface AuthService {
    String signUp(String username, String email, String name, String password, String role);
    String signUp(String username, String email, String name, String password);
    String registerUser(String email, String password, String role);
    AuthenticationResultType initiateAuth(String username, String password);
    void confirmAccount(String email, String code);
    void resendVerificationCode(String email);
    void changePassword(String accessToken, String currentPassword, String newPassword);
    void forgotPassword(String email);
    void confirmForgotPassword(String email, String code, String newPassword);
    void logout(String accessToken);
    void revokeAndDisableUser(String username, String email);
    UserResponseDTO syncFederatedUser();
}
