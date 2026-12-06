package com.tallerwebi.auth;

import com.tallerwebi.shared.exception.UnauthenticatedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.awscore.exception.AwsErrorDetails;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceCognitoTest {

    @Mock
    private CognitoIdentityProviderClient cognitoClientMock;

    private AuthServiceCognitoImpl authService;

    private final String userPoolId = "us-east-2_VC8Y8bmH6";
    private final String clientId = "2khbg32qg25k008sjd0lavj9dc";
    private final String clientSecret = "test-client-secret-not-real";
    private final String awsRegion = "us-east-2";

    @BeforeEach
    public void setUp() {
        authService = new AuthServiceCognitoImpl(
                cognitoClientMock,
                userPoolId,
                clientId,
                clientSecret,
                awsRegion
        );
    }

    @Test
    public void testInitWithoutClientDoesNotFail() {
        AuthServiceCognitoImpl defaultService = new AuthServiceCognitoImpl();
        org.springframework.test.util.ReflectionTestUtils.setField(defaultService, "awsRegion", "us-east-2");
        assertDoesNotThrow(defaultService::init);
    }

    @Test
    public void testSignUpCalculatesSecretHashAndSendsMandatoryAttributes() {
        SignUpResponse mockResponse = SignUpResponse.builder().userSub("user-sub-uuid-1234").build();
        when(cognitoClientMock.signUp(any(SignUpRequest.class))).thenReturn(mockResponse);

        String username = "usuarioTest";
        String email = "test@barfinder.com";
        String name = "Juan Perez";
        String password = "Password123!";

        String cognitoId = authService.signUp(username, email, name, password, "ROLE_CLIENTE");

        assertEquals("user-sub-uuid-1234", cognitoId);

        ArgumentCaptor<SignUpRequest> captor = ArgumentCaptor.forClass(SignUpRequest.class);
        verify(cognitoClientMock, times(1)).signUp(captor.capture());

        SignUpRequest sentRequest = captor.getValue();
        assertEquals(clientId, sentRequest.clientId());
        assertEquals(username, sentRequest.username());

        String expectedHash = calculateExpectedSecretHash(username, clientId, clientSecret);
        assertEquals(expectedHash, sentRequest.secretHash());

        boolean hasEmail = sentRequest.userAttributes().stream()
                .anyMatch(attr -> "email".equals(attr.name()) && email.equals(attr.value()));
        boolean hasName = sentRequest.userAttributes().stream()
                .anyMatch(attr -> "name".equals(attr.name()) && name.equals(attr.value()));

        assertTrue(hasEmail, "Must contain email attribute");
        assertTrue(hasName, "Must contain mandatory name attribute");
    }

    @Test
    public void testSignUpWithEmailAsUsernameFallbackAndNoRole() {
        SignUpResponse mockResponse = SignUpResponse.builder().userSub("user-sub-5678").build();
        when(cognitoClientMock.signUp(any(SignUpRequest.class))).thenReturn(mockResponse);

        String email = "test@barfinder.com";
        String password = "Password123!";

        String cognitoId = authService.signUp(null, email, null, password);

        assertEquals("user-sub-5678", cognitoId);
        verify(cognitoClientMock, never()).adminAddUserToGroup(any(AdminAddUserToGroupRequest.class));
    }

    @Test
    public void testSignUpWithRegisterUser() {
        SignUpResponse mockResponse = SignUpResponse.builder().userSub("user-sub-9999").build();
        when(cognitoClientMock.signUp(any(SignUpRequest.class))).thenReturn(mockResponse);

        String cognitoId = authService.registerUser("test@barfinder.com", "Password123!", "CLIENTE");

        assertEquals("user-sub-9999", cognitoId);
    }

    @Test
    public void testSignUpGroupAssignmentFailureIgnored() {
        SignUpResponse mockResponse = SignUpResponse.builder().userSub("user-sub-uuid-1234").build();
        when(cognitoClientMock.signUp(any(SignUpRequest.class))).thenReturn(mockResponse);
        doThrow(RuntimeException.class).when(cognitoClientMock).adminAddUserToGroup(any(AdminAddUserToGroupRequest.class));

        assertDoesNotThrow(() -> authService.signUp("user1", "test@barfinder.com", "Name", "Pass123!", "ADMIN"));
    }

    @Test
    public void testSignUpThrowsCognitoException() {
        CognitoIdentityProviderException ex = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("User exists").build())
                .build();
        when(cognitoClientMock.signUp(any(SignUpRequest.class))).thenThrow(ex);

        RuntimeException thrown = assertThrows(RuntimeException.class, () ->
                authService.signUp("user1", "test@barfinder.com", "Name", "Pass123!", "ROLE"));
        assertTrue(thrown.getMessage().contains("Identity provider error"));
    }

    @Test
    public void testInitiateAuthExecutesUserPasswordAuthWithSecretHash() {
        AuthenticationResultType resultType = AuthenticationResultType.builder()
                .accessToken("mock-access-token")
                .idToken("mock-id-token")
                .refreshToken("mock-refresh-token")
                .build();
        InitiateAuthResponse mockAuthResponse = InitiateAuthResponse.builder()
                .authenticationResult(resultType)
                .build();

        when(cognitoClientMock.initiateAuth(any(InitiateAuthRequest.class))).thenReturn(mockAuthResponse);

        String username = "usuarioTest";
        String password = "Password123!";

        AuthenticationResultType result = authService.initiateAuth(username, password);

        assertNotNull(result);
        assertEquals("mock-access-token", result.accessToken());

        ArgumentCaptor<InitiateAuthRequest> captor = ArgumentCaptor.forClass(InitiateAuthRequest.class);
        verify(cognitoClientMock, times(1)).initiateAuth(captor.capture());

        InitiateAuthRequest sentRequest = captor.getValue();
        assertEquals(AuthFlowType.USER_PASSWORD_AUTH, sentRequest.authFlow());
        assertEquals(clientId, sentRequest.clientId());
        assertEquals(username, sentRequest.authParameters().get("USERNAME"));
        assertEquals(password, sentRequest.authParameters().get("PASSWORD"));
    }

    @Test
    public void testInitiateAuthFallsBackToAdminInitiateAuth() {
        CognitoIdentityProviderException flowDisabledEx = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("USER_PASSWORD_AUTH flow not enabled for client").build())
                .build();
        when(cognitoClientMock.initiateAuth(any(InitiateAuthRequest.class))).thenThrow(flowDisabledEx);

        AuthenticationResultType resultType = AuthenticationResultType.builder().accessToken("admin-token").build();
        AdminInitiateAuthResponse adminResponse = AdminInitiateAuthResponse.builder().authenticationResult(resultType).build();
        when(cognitoClientMock.adminInitiateAuth(any(AdminInitiateAuthRequest.class))).thenReturn(adminResponse);

        AuthenticationResultType result = authService.initiateAuth("user1@test.com", "Pass123!");
        assertNotNull(result);
        assertEquals("admin-token", result.accessToken());
    }

    @Test
    public void testInitiateAuthInvalidCredentialsThrowsUnauthenticatedException() {
        when(cognitoClientMock.initiateAuth(any(InitiateAuthRequest.class)))
                .thenThrow(NotAuthorizedException.builder().message("Invalid").build());

        UnauthenticatedException ex = assertThrows(UnauthenticatedException.class,
                () -> authService.initiateAuth("user1", "badpass"));
        assertEquals("Invalid username or password.", ex.getMessage());
    }

    @Test
    public void testInitiateAuthUserNotFoundThrowsUnauthenticatedException() {
        when(cognitoClientMock.initiateAuth(any(InitiateAuthRequest.class)))
                .thenThrow(UserNotFoundException.builder().message("Not found").build());

        UnauthenticatedException ex = assertThrows(UnauthenticatedException.class,
                () -> authService.initiateAuth("unknown", "pass"));
        assertEquals("Invalid username or password.", ex.getMessage());
    }

    @Test
    public void testInitiateAuthGenericCognitoException() {
        CognitoIdentityProviderException ex = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("Internal Server Error").build())
                .build();
        when(cognitoClientMock.initiateAuth(any(InitiateAuthRequest.class))).thenThrow(ex);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> authService.initiateAuth("user1", "pass"));
        assertTrue(thrown.getMessage().contains("Cognito authentication error"));
    }

    @Test
    public void testConfirmAccountSuccess() {
        doReturn(ConfirmSignUpResponse.builder().build()).when(cognitoClientMock).confirmSignUp(any(ConfirmSignUpRequest.class));
        assertDoesNotThrow(() -> authService.confirmAccount("user@test.com", "123456"));
    }

    @Test
    public void testConfirmAccountFailureThrowsException() {
        CognitoIdentityProviderException ex = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("Invalid code").build())
                .build();
        doThrow(ex).when(cognitoClientMock).confirmSignUp(any(ConfirmSignUpRequest.class));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> authService.confirmAccount("user@test.com", "000000"));
        assertTrue(thrown.getMessage().contains("Error verifying account in Cognito"));
    }

    @Test
    public void testConfirmAccountCodeMismatchThrowsIllegalArgument() {
        doThrow(CodeMismatchException.builder().message("Mismatch").build())
                .when(cognitoClientMock).confirmSignUp(any(ConfirmSignUpRequest.class));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.confirmAccount("user@test.com", "000000"));
        assertEquals("El código de verificación proporcionado es incorrecto.", ex.getMessage());
    }

    @Test
    public void testConfirmAccountExpiredCodeThrowsIllegalArgument() {
        doThrow(ExpiredCodeException.builder().message("Expired").build())
                .when(cognitoClientMock).confirmSignUp(any(ConfirmSignUpRequest.class));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.confirmAccount("user@test.com", "000000"));
        assertEquals("El código de verificación ha expirado.", ex.getMessage());
    }

    @Test
    public void testResendVerificationCodeSuccess() {
        doReturn(ResendConfirmationCodeResponse.builder().build()).when(cognitoClientMock).resendConfirmationCode(any(ResendConfirmationCodeRequest.class));
        assertDoesNotThrow(() -> authService.resendVerificationCode("user@test.com"));
    }

    @Test
    public void testResendVerificationCodeExpiredOrMismatchThrowsIllegalArgument() {
        doThrow(ExpiredCodeException.builder().message("Expired").build())
                .when(cognitoClientMock).resendConfirmationCode(any(ResendConfirmationCodeRequest.class));

        assertThrows(IllegalArgumentException.class, () -> authService.resendVerificationCode("user@test.com"));
    }

    @Test
    public void testResendVerificationCodeFailureThrowsException() {
        CognitoIdentityProviderException ex = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("Limit exceeded").build())
                .build();
        doThrow(ex).when(cognitoClientMock).resendConfirmationCode(any(ResendConfirmationCodeRequest.class));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> authService.resendVerificationCode("user@test.com"));
        assertTrue(thrown.getMessage().contains("Error resending verification code"));
    }

    @Test
    public void testChangePasswordSuccess() {
        doReturn(ChangePasswordResponse.builder().build()).when(cognitoClientMock).changePassword(any(ChangePasswordRequest.class));
        assertDoesNotThrow(() -> authService.changePassword("valid-token", "oldPass", "newPass123!"));
    }

    @Test
    public void testChangePasswordNullTokenThrowsUnauthenticated() {
        UnauthenticatedException ex = assertThrows(UnauthenticatedException.class,
                () -> authService.changePassword(null, "oldPass", "newPass"));
        assertEquals("Access token is required to change password.", ex.getMessage());
    }

    @Test
    public void testChangePasswordNotAuthorizedThrowsUnauthenticated() {
        doThrow(NotAuthorizedException.builder().message("Not Authorized").build())
                .when(cognitoClientMock).changePassword(any(ChangePasswordRequest.class));

        UnauthenticatedException ex = assertThrows(UnauthenticatedException.class,
                () -> authService.changePassword("token", "wrongOld", "newPass"));
        assertEquals("The current password provided is incorrect.", ex.getMessage());
    }

    @Test
    public void testChangePasswordInvalidPasswordPolicyThrowsIllegalArgument() {
        doThrow(InvalidPasswordException.builder().message("Weak pass").build())
                .when(cognitoClientMock).changePassword(any(ChangePasswordRequest.class));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.changePassword("token", "oldPass", "weak"));
        assertEquals("The new password does not meet required security policies.", ex.getMessage());
    }

    @Test
    public void testLogoutNullOrInvalidTokenThrowsUnauthenticated() {
        assertThrows(UnauthenticatedException.class, () -> authService.logout(null));
        assertThrows(UnauthenticatedException.class, () -> authService.logout("  "));

        doThrow(NotAuthorizedException.builder().message("Expired").build())
                .when(cognitoClientMock).globalSignOut(any(GlobalSignOutRequest.class));
        assertThrows(UnauthenticatedException.class, () -> authService.logout("expired-token"));
    }

    @Test
    public void testChangePasswordCognitoException() {
        CognitoIdentityProviderException ex = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("Custom Error").build())
                .build();
        doThrow(ex).when(cognitoClientMock).changePassword(any(ChangePasswordRequest.class));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> authService.changePassword("token", "oldPass", "newPass"));
        assertTrue(thrown.getMessage().contains("Error changing password"));
    }

    @Test
    public void testForgotPasswordCalculatesSecretHashAndSendsRequest() {
        doReturn(ForgotPasswordResponse.builder().build())
                .when(cognitoClientMock).forgotPassword(any(ForgotPasswordRequest.class));

        String email = "test@barfinder.com";
        authService.forgotPassword(email);

        ArgumentCaptor<ForgotPasswordRequest> captor = ArgumentCaptor.forClass(ForgotPasswordRequest.class);
        verify(cognitoClientMock, times(1)).forgotPassword(captor.capture());

        ForgotPasswordRequest sentRequest = captor.getValue();
        assertEquals(clientId, sentRequest.clientId());
        assertEquals("test_at_barfinder.com", sentRequest.username());

        String expectedHash = calculateExpectedSecretHash("test_at_barfinder.com", clientId, clientSecret);
        assertEquals(expectedHash, sentRequest.secretHash());
    }

    @Test
    public void testForgotPasswordUserNotFoundDoesNotThrowToPreventEnumeration() {
        doThrow(UserNotFoundException.builder().message("User not found").build())
                .when(cognitoClientMock).forgotPassword(any(ForgotPasswordRequest.class));

        assertDoesNotThrow(() -> authService.forgotPassword("notfound@barfinder.com"));
    }

    @Test
    public void testForgotPasswordGenericCognitoExceptionThrows() {
        CognitoIdentityProviderException ex = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("Internal AWS Error").build())
                .build();
        doThrow(ex).when(cognitoClientMock).forgotPassword(any(ForgotPasswordRequest.class));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> authService.forgotPassword("user@test.com"));
        assertTrue(thrown.getMessage().contains("Error initiating password recovery in Cognito"));
    }

    @Test
    public void testConfirmForgotPasswordSuccessCalculatesSecretHash() {
        doReturn(ConfirmForgotPasswordResponse.builder().build())
                .when(cognitoClientMock).confirmForgotPassword(any(ConfirmForgotPasswordRequest.class));

        String email = "test@barfinder.com";
        String code = "123456";
        String newPassword = "NewSecurePassword123!";

        authService.confirmForgotPassword(email, code, newPassword);

        ArgumentCaptor<ConfirmForgotPasswordRequest> captor = ArgumentCaptor.forClass(ConfirmForgotPasswordRequest.class);
        verify(cognitoClientMock, times(1)).confirmForgotPassword(captor.capture());

        ConfirmForgotPasswordRequest sentRequest = captor.getValue();
        assertEquals(clientId, sentRequest.clientId());
        assertEquals("test_at_barfinder.com", sentRequest.username());
        assertEquals(code, sentRequest.confirmationCode());
        assertEquals(newPassword, sentRequest.password());

        String expectedHash = calculateExpectedSecretHash("test_at_barfinder.com", clientId, clientSecret);
        assertEquals(expectedHash, sentRequest.secretHash());
    }

    @Test
    public void testConfirmForgotPasswordCodeMismatchThrowsIllegalArgument() {
        doThrow(CodeMismatchException.builder().message("Invalid code").build())
                .when(cognitoClientMock).confirmForgotPassword(any(ConfirmForgotPasswordRequest.class));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.confirmForgotPassword("test@barfinder.com", "000000", "NewPass123!"));
        assertEquals("El código de verificación proporcionado es incorrecto.", ex.getMessage());
    }

    @Test
    public void testConfirmForgotPasswordExpiredCodeThrowsIllegalArgument() {
        doThrow(ExpiredCodeException.builder().message("Expired").build())
                .when(cognitoClientMock).confirmForgotPassword(any(ConfirmForgotPasswordRequest.class));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.confirmForgotPassword("test@barfinder.com", "123456", "NewPass123!"));
        assertEquals("El código de verificación ha expirado.", ex.getMessage());
    }

    @Test
    public void testConfirmForgotPasswordInvalidPasswordPolicyThrowsIllegalArgument() {
        doThrow(InvalidPasswordException.builder().message("Weak").build())
                .when(cognitoClientMock).confirmForgotPassword(any(ConfirmForgotPasswordRequest.class));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.confirmForgotPassword("test@barfinder.com", "123456", "weak"));
        assertEquals("La nueva contraseña no cumple con las políticas de seguridad requeridas.", ex.getMessage());
    }

    @Test
    public void testCalculateSecretHashHelperDirectCall() {
        String hash = authService.calculateSecretHash("test@barfinder.com");
        String expected = calculateExpectedSecretHash("test_at_barfinder.com", clientId, clientSecret);
        assertEquals(expected, hash);
    }

    private String calculateExpectedSecretHash(String username, String clientId, String clientSecret) {
        try {
            SecretKeySpec signingKey = new SecretKeySpec(
                    clientSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(signingKey);
            byte[] rawHmac = mac.doFinal((username + clientId).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testMaskEmailInCognitoService() {
        assertEquals("ya***@gmail.com", authService.maskEmail("yamil@gmail.com"));
        assertEquals("te***@barfinder.com", authService.maskEmail("test@barfinder.com"));
        assertEquals("[EMPTY]", authService.maskEmail(null));
        assertEquals("[EMPTY]", authService.maskEmail(""));
    }

    @Test
    public void testRevokeAndDisableUserExecutesGlobalSignOutAndDisableUser() {
        authService.revokeAndDisableUser("juan_perez", "juan@test.com");

        ArgumentCaptor<AdminUserGlobalSignOutRequest> signOutCaptor = ArgumentCaptor.forClass(AdminUserGlobalSignOutRequest.class);
        verify(cognitoClientMock).adminUserGlobalSignOut(signOutCaptor.capture());
        assertEquals(userPoolId, signOutCaptor.getValue().userPoolId());
        assertEquals("juan_perez", signOutCaptor.getValue().username());

        ArgumentCaptor<AdminDisableUserRequest> disableCaptor = ArgumentCaptor.forClass(AdminDisableUserRequest.class);
        verify(cognitoClientMock).adminDisableUser(disableCaptor.capture());
        assertEquals(userPoolId, disableCaptor.getValue().userPoolId());
        assertEquals("juan_perez", disableCaptor.getValue().username());
    }

    @Test
    public void testRevokeAndDisableUserWithEmailFallbackAndExceptionPropagation() {
        CognitoIdentityProviderException cognitoEx = (CognitoIdentityProviderException) CognitoIdentityProviderException.builder()
                .awsErrorDetails(AwsErrorDetails.builder().errorMessage("Cognito failure").build())
                .build();
        doThrow(cognitoEx).when(cognitoClientMock).adminDisableUser(any(AdminDisableUserRequest.class));

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> authService.revokeAndDisableUser(null, "juan@test.com"));
        assertTrue(thrown.getMessage().contains("Cognito failure"));
    }
}