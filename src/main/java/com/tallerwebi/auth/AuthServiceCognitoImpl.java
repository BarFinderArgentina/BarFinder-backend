package com.tallerwebi.auth;

import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Manager;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.User;
import com.tallerwebi.shared.MaskingUtils;
import com.tallerwebi.shared.exception.UnauthenticatedException;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.dto.UserResponseDTO;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.auth.credentials.AnonymousCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Implementation of AuthService interacting with AWS Cognito Identity Provider.
 */
@Service("authService")
public class AuthServiceCognitoImpl implements AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthServiceCognitoImpl.class);

    @Value("${aws.cognito.user-pool-id:${AWS_COGNITO_USER_POOL_ID:us-east-2_VC8Y8bmH6}}")
    private String userPoolId;

    @Value("${aws.cognito.client-id:${AWS_COGNITO_CLIENT_ID:2khbg32qg25k008sjd0lavj9dc}}")
    private String clientId;

    @Value("${aws.cognito.client-secret:${AWS_COGNITO_CLIENT_SECRET:ae097el5itab5gf8t699qhqk7dj80t3ur3qgi23tct4gsjkh061}}")
    private String clientSecret;

    @Value("${cloud.aws.region.static:${aws.region:${AWS_REGION:us-east-2}}}")
    private String awsRegion;

    @Value("${cloud.aws.credentials.access-key:${aws.access-key-id:${AWS_ACCESS_KEY_ID:}}}")
    private String accessKeyId;

    @Value("${cloud.aws.credentials.secret-key:${aws.secret-access-key:${AWS_SECRET_ACCESS_KEY:}}}")
    private String secretAccessKey;

    @Autowired(required = false)
    private CognitoIdentityProviderClient cognitoClient;

    public AuthServiceCognitoImpl() {
    }

    public AuthServiceCognitoImpl(CognitoIdentityProviderClient cognitoClient,
                                 String userPoolId,
                                 String clientId,
                                 String clientSecret,
                                 String awsRegion) {
        this.cognitoClient = cognitoClient;
        this.userPoolId = userPoolId;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.awsRegion = awsRegion;
    }

    public void setCognitoClient(CognitoIdentityProviderClient cognitoClient) {
        this.cognitoClient = cognitoClient;
    }

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void init() {
        if (this.cognitoClient == null) {
            var builder = CognitoIdentityProviderClient.builder()
                    .region(Region.of(awsRegion));

            if (accessKeyId != null && !accessKeyId.isBlank() && secretAccessKey != null && !secretAccessKey.isBlank()) {
                LOGGER.info("🔑 Inicializando CognitoIdentityProviderClient con StaticCredentialsProvider (AccessKey: {})", MaskingUtils.maskSensitiveKey(accessKeyId));
                builder.credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId.trim(), secretAccessKey.trim())
                ));
            } else {
                LOGGER.warn("⚠️ No se configuraron credenciales IAM (accessKeyId / secretAccessKey). Usando AnonymousCredentialsProvider."
                        + " Las operaciones administrativas (como asignación de grupos) fallarán.");
                builder.credentialsProvider(AnonymousCredentialsProvider.create());
            }

            this.cognitoClient = builder.build();
        }
    }

    public String calculateSecretHash(String emailOrUsername) {
        String cognitoUsername = resolverCognitoUsername(emailOrUsername);
        return calculateSecretHash(cognitoUsername, this.clientId, this.clientSecret);
    }

    public String calculateSecretHash(String username, String clientId, String clientSecret) {
        String hmacSha256Algorithm = "HmacSHA256";
        SecretKeySpec signingKey = new SecretKeySpec(
                clientSecret.getBytes(StandardCharsets.UTF_8),
                hmacSha256Algorithm);
        try {
            Mac mac = Mac.getInstance(hmacSha256Algorithm);
            mac.init(signingKey);
            byte[] rawHmac = mac.doFinal((username + clientId).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("Error calculating secret hash for Cognito", e);
        }
    }

    @Override
    public String signUp(String username, String email, String name, String password, String role) {
        try {
            String cognitoUsername = (username != null && !username.isBlank() && !username.contains("@"))
                    ? username
                    : (email != null && email.contains("@") ? email.replace("@", "_at_") : email);

            String secretHash = calculateSecretHash(cognitoUsername, clientId, clientSecret);

            SignUpRequest signUpRequest = SignUpRequest.builder()
                    .clientId(clientId)
                    .username(cognitoUsername)
                    .password(password)
                    .secretHash(secretHash)
                    .userAttributes(
                            AttributeType.builder().name("email").value(email).build(),
                            AttributeType.builder().name("name").value(name != null && !name.isBlank() ? name : email).build()
                    )
                    .build();

            SignUpResponse signUpResponse = cognitoClient.signUp(signUpRequest);
            String cognitoId = signUpResponse.userSub();

            if (userPoolId != null && !userPoolId.isBlank() && role != null && !role.isBlank()) {
                try {
                    AdminAddUserToGroupRequest groupRequest = AdminAddUserToGroupRequest.builder()
                            .userPoolId(userPoolId)
                            .username(cognitoUsername)
                            .groupName(role)
                            .build();
                    cognitoClient.adminAddUserToGroup(groupRequest);
                    LOGGER.info("✅ ÉXITO: Usuario {} asignado al grupo {} en Cognito", MaskingUtils.maskEmail(cognitoUsername), role);
                } catch (Exception e) {
                    LOGGER.error("❌ ERROR CRÍTICO COGNITO: Falló la asignación del grupo {} para el usuario {}", role, MaskingUtils.maskEmail(cognitoUsername));
                    LOGGER.error("Detalle del error de AWS: ", e);
                }
            }

            return cognitoId;
        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Identity provider error (SignUp): " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    @Override
    public String signUp(String username, String email, String name, String password) {
        return signUp(username, email, name, password, null);
    }

    @Override
    public String registerUser(String email, String password, String role) {
        String cognitoUsername = (email != null && email.contains("@")) ? email.replace("@", "_at_") : email;
        return signUp(cognitoUsername, email, email, password, role);
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    @org.springframework.context.annotation.Lazy
    private com.tallerwebi.user.UserRepository userRepository;

    private String resolverCognitoUsername(String emailOrUsername) {
        if (emailOrUsername == null || emailOrUsername.isBlank()) {
            return emailOrUsername;
        }
        if (userRepository != null) {
            try {
                com.tallerwebi.user.User u = userRepository.findByEmail(emailOrUsername);
                if (u == null) {
                    u = userRepository.findByUsername(emailOrUsername);
                }
                if (u != null) {
                    if (u.getUsername() != null && !u.getUsername().isBlank()) {
                        return u.getUsername();
                    }
                    if (u.getEmail() != null && u.getEmail().contains("@")) {
                        return u.getEmail().replace("@", "_at_");
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return emailOrUsername.contains("@") ? emailOrUsername.replace("@", "_at_") : emailOrUsername;
    }

    @Override
    public AuthenticationResultType initiateAuth(String username, String password) {
        try {
            String cognitoUsername = resolverCognitoUsername(username);
            String secretHash = calculateSecretHash(cognitoUsername, clientId, clientSecret);

            Map<String, String> authParameters = new HashMap<>();
            authParameters.put("USERNAME", cognitoUsername);
            authParameters.put("PASSWORD", password);
            authParameters.put("SECRET_HASH", secretHash);

            InitiateAuthRequest authRequest = InitiateAuthRequest.builder()
                    .authFlow(AuthFlowType.USER_PASSWORD_AUTH)
                    .clientId(clientId)
                    .authParameters(authParameters)
                    .build();

            try {
                InitiateAuthResponse authResponse = cognitoClient.initiateAuth(authRequest);
                return authResponse.authenticationResult();
            } catch (CognitoIdentityProviderException e) {
                if (e.awsErrorDetails() != null && e.awsErrorDetails().errorMessage() != null
                        && e.awsErrorDetails().errorMessage().contains("USER_PASSWORD_AUTH flow not enabled")) {
                    try {
                        AdminInitiateAuthRequest adminAuthRequest = AdminInitiateAuthRequest.builder()
                                .userPoolId(userPoolId)
                                .clientId(clientId)
                                .authFlow(AuthFlowType.ADMIN_USER_PASSWORD_AUTH)
                                .authParameters(authParameters)
                                .build();
                        AdminInitiateAuthResponse adminResponse = cognitoClient.adminInitiateAuth(adminAuthRequest);
                        return adminResponse.authenticationResult();
                    } catch (Exception adminEx) {
                        throw e;
                    }
                }
                throw e;
            }
        } catch (NotAuthorizedException | UserNotFoundException e) {
            throw new UnauthenticatedException("Invalid username or password.");
        } catch (CognitoIdentityProviderException e) {
            String errorMsg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            if (errorMsg != null && (errorMsg.contains("Incorrect username or password")
                    || errorMsg.contains("User does not exist")
                    || errorMsg.contains("NotAuthorized"))) {
                throw new UnauthenticatedException("Invalid username or password.");
            }
            throw new RuntimeException("Cognito authentication error (InitiateAuth): " + errorMsg, e);
        }
    }

    @Override
    public void confirmAccount(String email, String code) {
        try {
            String cognitoUsername = resolverCognitoUsername(email);
            String secretHash = calculateSecretHash(cognitoUsername, clientId, clientSecret);

            ConfirmSignUpRequest confirmRequest = ConfirmSignUpRequest.builder()
                    .clientId(clientId)
                    .username(cognitoUsername)
                    .confirmationCode(code)
                    .secretHash(secretHash)
                    .build();

            cognitoClient.confirmSignUp(confirmRequest);
        } catch (CodeMismatchException e) {
            throw new IllegalArgumentException("El código de verificación proporcionado es incorrecto.", e);
        } catch (ExpiredCodeException e) {
            throw new IllegalArgumentException("El código de verificación ha expirado.", e);
        } catch (InvalidPasswordException e) {
            throw new IllegalArgumentException("La contraseña no cumple con las políticas de seguridad requeridas.", e);
        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error verifying account in Cognito: " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    @Override
    public void resendVerificationCode(String email) {
        try {
            String cognitoUsername = resolverCognitoUsername(email);
            String secretHash = calculateSecretHash(cognitoUsername, clientId, clientSecret);

            ResendConfirmationCodeRequest resendRequest = ResendConfirmationCodeRequest.builder()
                    .clientId(clientId)
                    .username(cognitoUsername)
                    .secretHash(secretHash)
                    .build();

            cognitoClient.resendConfirmationCode(resendRequest);
        } catch (CodeMismatchException e) {
            throw new IllegalArgumentException("El código de verificación proporcionado es incorrecto.", e);
        } catch (ExpiredCodeException e) {
            throw new IllegalArgumentException("El código de verificación ha expirado.", e);
        } catch (InvalidPasswordException e) {
            throw new IllegalArgumentException("La contraseña no cumple con las políticas de seguridad requeridas.", e);
        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error resending verification code: " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    @Override
    public void changePassword(String accessToken, String currentPassword, String newPassword) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new UnauthenticatedException("Access token is required to change password.");
        }
        try {
            ChangePasswordRequest request = ChangePasswordRequest.builder()
                    .previousPassword(currentPassword)
                    .proposedPassword(newPassword)
                    .accessToken(accessToken)
                    .build();

            cognitoClient.changePassword(request);
        } catch (NotAuthorizedException e) {
            throw new UnauthenticatedException("The current password provided is incorrect.");
        } catch (InvalidPasswordException e) {
            throw new IllegalArgumentException("The new password does not meet required security policies.", e);
        } catch (CognitoIdentityProviderException e) {
            String msg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            if (msg != null && (msg.toLowerCase().contains("incorrect") || msg.toLowerCase().contains("password"))) {
                throw new UnauthenticatedException("The current password provided is incorrect.");
            }
            throw new RuntimeException("Error changing password: " + msg, e);
        }
    }

    @Override
    public void forgotPassword(String email) {
        try {
            String cognitoUsername = resolverCognitoUsername(email);

            ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                    .clientId(clientId)
                    .username(cognitoUsername)
                    .secretHash(calculateSecretHash(email))
                    .build();

            cognitoClient.forgotPassword(request);
            LOGGER.info("✅ Solicitud de recuperación de contraseña enviada a Cognito para: {}", MaskingUtils.maskEmail(cognitoUsername));
        } catch (UserNotFoundException e) {
            LOGGER.warn("⚠️ Intento de recuperación de contraseña para usuario inexistente en Cognito: {}", maskEmail(email));
            // Evitar enumeración de usuarios en respuestas
        } catch (CognitoIdentityProviderException e) {
            String msg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            throw new RuntimeException("Error initiating password recovery in Cognito: " + msg, e);
        }
    }

    @Override
    public void confirmForgotPassword(String email, String code, String newPassword) {
        try {
            String cognitoUsername = resolverCognitoUsername(email);

            ConfirmForgotPasswordRequest request = ConfirmForgotPasswordRequest.builder()
                    .clientId(clientId)
                    .username(cognitoUsername)
                    .confirmationCode(code)
                    .password(newPassword)
                    .secretHash(calculateSecretHash(email))
                    .build();

            cognitoClient.confirmForgotPassword(request);
            LOGGER.info("✅ Contraseña restablecida exitosamente en Cognito para: {}", MaskingUtils.maskEmail(cognitoUsername));
        } catch (CodeMismatchException e) {
            throw new IllegalArgumentException("El código de verificación proporcionado es incorrecto.", e);
        } catch (ExpiredCodeException e) {
            throw new IllegalArgumentException("El código de verificación ha expirado.", e);
        } catch (InvalidPasswordException e) {
            throw new IllegalArgumentException("La nueva contraseña no cumple con las políticas de seguridad requeridas.", e);
        } catch (UserNotFoundException e) {
            throw new RuntimeException("Usuario no encontrado en el proveedor de identidad.", e);
        } catch (CognitoIdentityProviderException e) {
            String msg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            throw new RuntimeException("Error resetting password in Cognito: " + msg, e);
        }
    }

    @Override
    public void logout(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new UnauthenticatedException("Access token is required to perform logout.");
        }
        try {
            GlobalSignOutRequest request = GlobalSignOutRequest.builder()
                    .accessToken(accessToken)
                    .build();

            cognitoClient.globalSignOut(request);
        } catch (NotAuthorizedException e) {
            throw new UnauthenticatedException("Session expired or invalid access token.");
        } catch (CognitoIdentityProviderException e) {
            String msg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            throw new RuntimeException("Error during Global Sign-Out in Cognito: " + msg, e);
        }
    }

    @Override
    public void revokeAndDisableUser(String username, String email) {
        String cognitoUsername = (username != null && !username.isBlank() && !username.contains("@"))
                ? username.trim()
                : (email != null && email.contains("@") ? email.trim().replace("@", "_at_") : email);
        if (cognitoUsername == null || cognitoUsername.isBlank()) {
            throw new IllegalArgumentException("Username or email is required to revoke Cognito account.");
        }
        try {
            AdminUserGlobalSignOutRequest signOutRequest = AdminUserGlobalSignOutRequest.builder()
                    .userPoolId(userPoolId)
                    .username(cognitoUsername)
                    .build();
            cognitoClient.adminUserGlobalSignOut(signOutRequest);

            AdminDisableUserRequest disableRequest = AdminDisableUserRequest.builder()
                    .userPoolId(userPoolId)
                    .username(cognitoUsername)
                    .build();
            cognitoClient.adminDisableUser(disableRequest);

            LOGGER.info("Cuenta revocada y deshabilitada en Cognito para: {}", MaskingUtils.maskEmail(cognitoUsername));
        } catch (CognitoIdentityProviderException e) {
            String msg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            throw new RuntimeException("Error revoking and disabling user in Cognito: " + msg, e);
        }
    }

    @Override
    @Transactional
    public UserResponseDTO syncFederatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthToken)) {
            throw new IllegalStateException("No se encontró un JWT válido en el SecurityContext.");
        }

        Jwt jwt = jwtAuthToken.getToken();

        // 1. Extraer identificadores del JWT emitido por Cognito
        String cognitoId = jwt.getClaimAsString("sub");
        if (cognitoId == null || cognitoId.isBlank()) {
            cognitoId = jwt.getSubject();
        }
        if (cognitoId == null || cognitoId.isBlank()) {
            throw new IllegalArgumentException("El claim 'sub' no está presente en el JWT.");
        }

        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El claim 'email' no está presente en el JWT.");
        }

        String fullName = jwt.getClaimAsString("name");
        if (fullName == null || fullName.isBlank()) {
            fullName = jwt.getClaimAsString("given_name");
        }
        if (fullName == null || fullName.isBlank()) {
            fullName = email.contains("@") ? email.substring(0, email.indexOf('@')) : "Usuario";
        }

        String pictureUrl = jwt.getClaimAsString("picture");

        // 2. Buscar si ya existe por cognitoId o por email
        User user = userRepository.findByCognitoId(cognitoId);
        if (user == null) {
            user = userRepository.findByEmail(email);
        }
        if (user != null && Boolean.TRUE.equals(user.getDeleted())) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: User account has been deleted.");
        }

        if (user == null) {
            // 3. Crear nuevo Customer con ROLE_CLIENTE por defecto
            String baseUsername = email.contains("@") ? email.substring(0, email.indexOf('@')) : cognitoId;
            String uniqueUsername = baseUsername;
            if (userRepository.findByUsername(uniqueUsername) != null) {
                uniqueUsername = baseUsername + "_" + UUID.randomUUID().toString().substring(0, 5);
            }

            Customer newCustomer = Customer.builder()
                    .cognitoId(cognitoId)
                    .email(email)
                    .fullName(fullName)
                    .username(uniqueUsername)
                    .profilePictureUrl(pictureUrl)
                    .createdAt(LocalDate.now())
                    .active(true)
                    .accumulatedPoints(0)
                    .build();

            user = userRepository.save(newCustomer);

            // Asignar grupo ROLE_CLIENTE en Cognito User Pool en background si hay credenciales
            assignCognitoGroupIfPossible(cognitoId, "ROLE_CLIENTE");
        } else {
            // 4. Usuario existente: actualizar datos si estaban vacíos o vincular cognitoId
            boolean modified = false;

            if ((user.getFullName() == null || user.getFullName().isBlank()) && fullName != null) {
                user.setFullName(fullName);
                modified = true;
            }

            if (user.getCognitoId() == null || user.getCognitoId().isBlank()) {
                user.setCognitoId(cognitoId);
                modified = true;
            }

            if (user.getProfilePictureUrl() == null && pictureUrl != null) {
                user.setProfilePictureUrl(pictureUrl);
                modified = true;
            }

            if (modified) {
                user = userRepository.save(user);
            }
        }

        return mapToResponseDTO(user);
    }

    private void assignCognitoGroupIfPossible(String username, String groupName) {
        if (userPoolId != null && !userPoolId.isBlank() && cognitoClient != null) {
            try {
                AdminAddUserToGroupRequest groupRequest = AdminAddUserToGroupRequest.builder()
                        .userPoolId(userPoolId)
                        .username(username)
                        .groupName(groupName)
                        .build();
                cognitoClient.adminAddUserToGroup(groupRequest);
            } catch (Exception e) {
                // Si la política IAM local no tiene permisos de admin, no bloquea el flujo
                LOGGER.debug("No se pudo asignar el grupo de Cognito '{}': {}", groupName, e.getMessage());
            }
        }
    }

    private UserResponseDTO mapToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getFullName());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        dto.setProfilePictureUrl(user.getProfilePictureUrl());

        if (user instanceof Customer customer) {
            if (customer.getBirthDate() != null) {
                dto.setBirthDate(customer.getBirthDate().toString());
            }
        } else if (user instanceof Owner owner) {
            dto.setCuit(owner.getCuit());
            dto.setCompanyName(owner.getCompanyName());
            dto.setTaxStatus(owner.getTaxStatus());
            dto.setCbu(owner.getCbu());
        } else if (user instanceof Manager manager) {
            dto.setCuil(manager.getCuil());
        }

        return dto;
    }

    /**
     * Enmascara correos para prevenir fuga de PII en logs (ej. ya***@gmail.com).
     */
    public String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "[EMPTY]";
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        if (atIndex > 0) {
            String local = trimmed.substring(0, atIndex);
            String domain = trimmed.substring(atIndex);
            if (local.length() <= 2) {
                return local.charAt(0) + "***" + domain;
            }
            return local.substring(0, 2) + "***" + domain;
        }
        int atPos = trimmed.indexOf("_at_");
        if (atPos > 0) {
            String local = trimmed.substring(0, atPos);
            String domain = trimmed.substring(atPos + 4);
            if (local.length() <= 2) {
                return local.charAt(0) + "***@" + domain;
            }
            return local.substring(0, 2) + "***@" + domain;
        }
        if (trimmed.length() <= 2) {
            return trimmed.charAt(0) + "***";
        }
        return trimmed.substring(0, 2) + "***";
    }
}