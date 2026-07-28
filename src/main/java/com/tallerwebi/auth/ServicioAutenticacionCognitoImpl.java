package com.tallerwebi.auth;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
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
            this.cognitoClient = CognitoIdentityProviderClient.builder()
                    .region(Region.of(awsRegion))
                    .build();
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
            String secretHash = calculateSecretHash(username, clientId, clientSecret);

            SignUpRequest signUpRequest = SignUpRequest.builder()
                    .clientId(clientId)
                    .username(username)
                    .password(password)
                    .secretHash(secretHash)
                    .userAttributes(
                            AttributeType.builder().name("email").value(email).build(),
                            AttributeType.builder().name("name").value(name != null && !name.isBlank() ? name : username).build()
                    )
                    .build();

            SignUpResponse signUpResponse = cognitoClient.signUp(signUpRequest);
            String cognitoId = signUpResponse.userSub();

            if (userPoolId != null && !userPoolId.isBlank() && rol != null && !rol.isBlank()) {
                try {
                    AdminAddUserToGroupRequest groupRequest = AdminAddUserToGroupRequest.builder()
                            .userPoolId(userPoolId)
                            .username(username)
                            .groupName(rol)
                            .build();
                    cognitoClient.adminAddUserToGroup(groupRequest);
                } catch (CognitoIdentityProviderException e) {
                    // En caso de que falle la asignación de grupo por permisos IAM de backend, se registra o ignora si ya fue registrado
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
        return signUp(email, email, email, password, rol);
    }

    /**
     * TAREA 4.2: Método de Login (InitiateAuth).
     * Ejecuta el flujo USER_PASSWORD_AUTH inyectando USERNAME, PASSWORD y SECRET_HASH obligatorio.
     */
    @Override
    public AuthenticationResultType initiateAuth(String username, String password) {
        try {
            String secretHash = calculateSecretHash(username, clientId, clientSecret);

            Map<String, String> authParameters = new HashMap<>();
            authParameters.put("USERNAME", username);
            authParameters.put("PASSWORD", password);
            authParameters.put("SECRET_HASH", secretHash);

            InitiateAuthRequest authRequest = InitiateAuthRequest.builder()
                    .authFlow(AuthFlowType.USER_PASSWORD_AUTH)
                    .clientId(clientId)
                    .authParameters(authParameters)
                    .build();

            InitiateAuthResponse authResponse = cognitoClient.initiateAuth(authRequest);
            return authResponse.authenticationResult();
        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error en la autenticación con Cognito (InitiateAuth): " + e.awsErrorDetails().errorMessage(), e);
        }
    }

    @Override
    public void confirmarCuenta(String email, String codigoValidacion) {
        try {
            String secretHash = calculateSecretHash(email, clientId, clientSecret);

            ConfirmSignUpRequest confirmRequest = ConfirmSignUpRequest.builder()
                    .clientId(clientId)
                    .username(email)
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
            String secretHash = calculateSecretHash(email, clientId, clientSecret);

            ResendConfirmationCodeRequest resendRequest = ResendConfirmationCodeRequest.builder()
                    .clientId(clientId)
                    .username(email)
                    .secretHash(secretHash)
                    .build();

            cognitoClient.resendConfirmationCode(resendRequest);
        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error al reenviar el código de verificación: " + e.awsErrorDetails().errorMessage(), e);
        }
    }
}
