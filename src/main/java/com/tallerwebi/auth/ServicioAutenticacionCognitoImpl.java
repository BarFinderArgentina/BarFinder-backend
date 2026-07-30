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

@Service("servicioAutenticacion")
public class ServicioAutenticacionCognitoImpl implements ServicioAutenticacion {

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

    public ServicioAutenticacionCognitoImpl() {
    }

    // Constructor para inyección manual (ej. en pruebas unitarias)
    public ServicioAutenticacionCognitoImpl(CognitoIdentityProviderClient cognitoClient,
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

    /**
     * TAREA 3: Lógica criptográfica para generar el Secret Hash de Cognito.
     * Retorna la cadena en Base64 resultante de aplicar HMAC-SHA256 al valor de username
     * concatenado con clientId, utilizando clientSecret como llave.
     */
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
            throw new RuntimeException("Error al calcular el secret hash para Cognito", e);
        }
    }

    /**
     * TAREA 4.1: Método de Registro (SignUp).
     * Recibe los datos del usuario, inyecta el SECRET_HASH y envía los atributos obligatorios email y name.
     */
    @Override
    public String signUp(String username, String email, String name, String password, String rol) {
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

            if (userPoolId != null && !userPoolId.isBlank() && rol != null && !rol.isBlank()) {
                try {
                    AdminAddUserToGroupRequest groupRequest = AdminAddUserToGroupRequest.builder()
                            .userPoolId(userPoolId)
                            .username(cognitoUsername)
                            .groupName(rol)
                            .build();
                    cognitoClient.adminAddUserToGroup(groupRequest);
                } catch (Exception e) {
                    // En caso de que falle la asignación de grupo por falta de credenciales IAM o permisos del backend, se ignora para no bloquear el registro del usuario
                }
            }

            return cognitoId;
        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error en el proveedor de identidad (SignUp): " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    @Override
    public String signUp(String username, String email, String name, String password) {
        return signUp(username, email, name, password, null);
    }

    @Override
    public String registrarUsuario(String email, String password, String rol) {
        String cognitoUsername = (email != null && email.contains("@")) ? email.replace("@", "_at_") : email;
        return signUp(cognitoUsername, email, email, password, rol);
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    @org.springframework.context.annotation.Lazy
    private com.tallerwebi.usuario.RepositorioUsuario repositorioUsuario;

    private String resolverCognitoUsername(String emailOrUsername) {
        if (emailOrUsername == null || emailOrUsername.isBlank()) {
            return emailOrUsername;
        }
        if (repositorioUsuario != null) {
            try {
                com.tallerwebi.usuario.Usuario u = repositorioUsuario.buscarPorEmail(emailOrUsername);
                if (u == null) {
                    u = repositorioUsuario.buscarPorUsername(emailOrUsername);
                }
                if (u != null) {
                    if (u instanceof com.tallerwebi.usuario.Cliente c && c.getUsername() != null && !c.getUsername().isBlank()) {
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

    /**
     * TAREA 4.2: Método de Login (InitiateAuth).
     * Ejecuta el flujo USER_PASSWORD_AUTH inyectando USERNAME, PASSWORD y SECRET_HASH obligatorio.
     */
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
            throw new RuntimeException("El usuario o contraseña son incorrectos", e);
        } catch (CognitoIdentityProviderException e) {
            String errorMsg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            if (errorMsg != null && (errorMsg.contains("Incorrect username or password") || errorMsg.contains("User does not exist") || errorMsg.contains("NotAuthorized"))) {
                throw new RuntimeException("El usuario o contraseña son incorrectos", e);
            }
            throw new RuntimeException("Error en la autenticación con Cognito (InitiateAuth): " + errorMsg, e);
        }
    }

    @Override
    public void confirmarCuenta(String email, String codigoValidacion) {
        try {
            String cognitoUsername = resolverCognitoUsername(email);
            String secretHash = calculateSecretHash(cognitoUsername, clientId, clientSecret);

            ConfirmSignUpRequest confirmRequest = ConfirmSignUpRequest.builder()
                    .clientId(clientId)
                    .username(cognitoUsername)
                    .confirmationCode(codigoValidacion)
                    .secretHash(secretHash)
                    .build();

            cognitoClient.confirmSignUp(confirmRequest);
        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error al verificar la cuenta en Cognito: " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    @Override
    public void reenviarCodigoValidacion(String email) {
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
            throw new RuntimeException("Error al reenviar el código de verificación: " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    @Override
    public void cambiarPassword(String accessToken, String passwordActual, String nuevaPassword) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new RuntimeException("Se requiere el token de acceso del usuario para cambiar la contraseña.");
        }
        try {
            ChangePasswordRequest request = ChangePasswordRequest.builder()
                    .previousPassword(passwordActual)
                    .proposedPassword(nuevaPassword)
                    .accessToken(accessToken)
                    .build();

            cognitoClient.changePassword(request);
        } catch (NotAuthorizedException e) {
            throw new RuntimeException("La contraseña actual ingresada es incorrecta.");
        } catch (InvalidPasswordException e) {
            throw new RuntimeException("La nueva contraseña no cumple con las políticas de seguridad requeridas.");
        } catch (CognitoIdentityProviderException e) {
            String msg = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage() : e.getMessage();
            if (msg != null && (msg.toLowerCase().contains("incorrect") || msg.toLowerCase().contains("password"))) {
                throw new RuntimeException("La contraseña actual ingresada es incorrecta.");
            }
            throw new RuntimeException("Error al cambiar la contraseña: " + msg, e);
        }
    }
}
