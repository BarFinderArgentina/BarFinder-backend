package com.tallerwebi.auth;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AnonymousCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of AuthService interacting with AWS Cognito Identity Provider.
 */
@Service("authService")
public class AuthServiceCognitoImpl implements AuthService {

    @Value("${aws.cognito.user-pool-id}")
    private String userPoolId;

    @Value("${aws.cognito.client-id}")
    private String clientId;

    @Value("${aws.cognito.client-secret}")
    private String clientSecret;

    @Value("${aws.region:us-east-2}")
    private String awsRegion;

    @Value("${aws.access-key-id:}")
    private String accessKeyId;

    @Value("${aws.secret-access-key:}")
    private String secretAccessKey;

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

    @PostConstruct
    public void init() {
        if (this.cognitoClient == null) {
            var builder = CognitoIdentityProviderClient.builder()
                    .region(Region.of(awsRegion));

            if (accessKeyId != null && !accessKeyId.isBlank() && secretAccessKey != null && !secretAccessKey.isBlank()) {
                builder.credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretAccessKey)
                ));
            } else {
                builder.credentialsProvider(AnonymousCredentialsProvider.create());
            }

            this.cognitoClient = builder.build();
        }
    }

    private String calculateSecretHash(String username, String clientId, String clientSecret) {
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
                } catch (Exception e) {
                    // Ignore group assignment failures if IAM permissions are restricted in dev environment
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
                    if (u instanceof com.tallerwebi.user.Customer c && c.getUsername() != null && !c.getUsername().isBlank()) {
                        return c.getUsername();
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
            throw new RuntimeException("Invalid username or password.", e);
        } catch (CognitoIdentityProviderException e) {
            String errorMsg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            if (errorMsg != null && (errorMsg.contains("Incorrect username or password") || errorMsg.contains("User does not exist") || errorMsg.contains("NotAuthorized"))) {
                throw new RuntimeException("Invalid username or password.", e);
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
        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error resending verification code: " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    @Override
    public void changePassword(String accessToken, String currentPassword, String newPassword) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new RuntimeException("Access token is required to change password.");
        }
        try {
            ChangePasswordRequest request = ChangePasswordRequest.builder()
                    .previousPassword(currentPassword)
                    .proposedPassword(newPassword)
                    .accessToken(accessToken)
                    .build();

            cognitoClient.changePassword(request);
        } catch (NotAuthorizedException e) {
            throw new RuntimeException("The current password provided is incorrect.");
        } catch (InvalidPasswordException e) {
            throw new RuntimeException("The new password does not meet required security policies.");
        } catch (CognitoIdentityProviderException e) {
            String msg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            if (msg != null && (msg.toLowerCase().contains("incorrect") || msg.toLowerCase().contains("password"))) {
                throw new RuntimeException("The current password provided is incorrect.");
            }
            throw new RuntimeException("Error changing password: " + msg, e);
        }
    }
}
