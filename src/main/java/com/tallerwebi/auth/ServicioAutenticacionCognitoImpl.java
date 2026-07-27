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

@Service("servicioAutenticacion")
public class ServicioAutenticacionCognitoImpl implements ServicioAutenticacion {

    @Value("${COGNITO_USER_ID:placeholder_client_id}")
    private String clientId;

    @Value("${COGNITO_CLIENT_SECRET:placeholder_secret}")
    private String clientSecret;

    @Value("${COGNITO_USER_POOL_ID:placeholder_pool_id}")
    private String userPoolId;

    @Value("${aws.region:us-east-2}")
    private String awsRegion;

    private CognitoIdentityProviderClient cognitoClient;

    @PostConstruct
    public void init() {
        this.cognitoClient = CognitoIdentityProviderClient.builder()
                .region(Region.of(awsRegion))
                .build();
    }

    @Override
    public String registrarUsuario(String email, String password, String rol) {
        try {
            String secretHash = calcularSecretHash(email);

            SignUpRequest signUpRequest = SignUpRequest.builder()
                    .clientId(clientId)
                    .username(email)
                    .password(password)
                    .secretHash(secretHash)
                    .userAttributes(
                            AttributeType.builder().name("email").value(email).build()
                    )
                    .build();

            SignUpResponse signUpResponse = cognitoClient.signUp(signUpRequest);
            String cognitoId = signUpResponse.userSub();

            AdminAddUserToGroupRequest groupRequest = AdminAddUserToGroupRequest.builder()
                    .userPoolId(userPoolId)
                    .username(email)
                    .groupName(rol)
                    .build();

            cognitoClient.adminAddUserToGroup(groupRequest);

            return cognitoId;

        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error en el proveedor de identidad: " + e.awsErrorDetails().errorMessage());
        }
    }

    private String calcularSecretHash(String userName) {
        String hmacSha256Algorithm = "HmacSHA256";
        SecretKeySpec signingKey = new SecretKeySpec(
                clientSecret.getBytes(StandardCharsets.UTF_8),
                hmacSha256Algorithm);
        try {
            Mac mac = Mac.getInstance(hmacSha256Algorithm);
            mac.init(signingKey);
            byte[] rawHmac = mac.doFinal((userName + clientId).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("Error al calcular el hash de seguridad", e);
        }
    }

    @Override
    public void confirmarCuenta(String email, String codigoValidacion) {
        try {
            String secretHash = calcularSecretHash(email);

            ConfirmSignUpRequest confirmRequest = ConfirmSignUpRequest.builder()
                    .clientId(clientId)
                    .username(email)
                    .confirmationCode(codigoValidacion)
                    .secretHash(secretHash)
                    .build();

            cognitoClient.confirmSignUp(confirmRequest);

        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error al verificar la cuenta: " + e.awsErrorDetails().errorMessage());
        }
    }

    @Override
    public void reenviarCodigoValidacion(String email) {
        try {
            String secretHash = calcularSecretHash(email);

            ResendConfirmationCodeRequest resendRequest = ResendConfirmationCodeRequest.builder()
                    .clientId(clientId)
                    .username(email)
                    .secretHash(secretHash)
                    .build();

            cognitoClient.resendConfirmationCode(resendRequest);

        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error al reenviar el código: " + e.awsErrorDetails().errorMessage());
        }
    }
}
