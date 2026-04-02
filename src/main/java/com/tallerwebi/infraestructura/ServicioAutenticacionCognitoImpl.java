package com.tallerwebi.infraestructura;

import com.tallerwebi.dominio.ServicioAutenticacion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service("servicioAutenticacion")
public class ServicioAutenticacionCognitoImpl implements ServicioAutenticacion {

    @Value("${COGNITO_USER_ID}")
    private String clientId;

    @Value("${COGNITO_CLIENT_SECRET}")
    private String clientSecret;

    @Value("${COGNITO_USER_POOL_ID}")
    private String userPoolId;

    private final CognitoIdentityProviderClient cognitoClient;

    public ServicioAutenticacionCognitoImpl() {
        this.cognitoClient = CognitoIdentityProviderClient.create();
    }

    @Override
    public String registrarUsuario(String email, String password, String rol) {
        try {
            // Calculamos el Secret Hash que Amazon nos exige
            String secretHash = calcularSecretHash(email);

            SignUpRequest signUpRequest = SignUpRequest.builder()
                    .clientId(clientId)
                    .username(email)
                    .password(password)
                    .secretHash(secretHash) // <--- ESTO SOLUCIONA EL ERROR
                    .userAttributes(
                            AttributeType.builder().name("email").value(email).build()
                    )
                    .build();

            SignUpResponse signUpResponse = cognitoClient.signUp(signUpRequest);
            String cognitoId = signUpResponse.userSub();

            // Asignación de grupo (Rol)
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

    /**
     * Fórmula oficial de AWS para calcular el SECRET_HASH:
     * Base64(HMAC-SHA256(Secret, Message)) donde Message = Username + ClientID
     */
    private String calcularSecretHash(String userName) {
        String HMAC_SHA256_ALGORITHM = "HmacSHA256";
        SecretKeySpec signingKey = new SecretKeySpec(
                clientSecret.getBytes(StandardCharsets.UTF_8),
                HMAC_SHA256_ALGORITHM);
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256_ALGORITHM);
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
            // Amazon nos vuelve a pedir el Hash de seguridad para confirmar
            String secretHash = calcularSecretHash(email);

            ConfirmSignUpRequest confirmRequest = ConfirmSignUpRequest.builder()
                    .clientId(clientId)
                    .username(email)
                    .confirmationCode(codigoValidacion)
                    .secretHash(secretHash)
                    .build();

            // Enviamos el código a AWS
            cognitoClient.confirmSignUp(confirmRequest);

        } catch (CognitoIdentityProviderException e) {
            throw new RuntimeException("Error al verificar la cuenta: " + e.awsErrorDetails().errorMessage());
        }
    }

    @Override
    public void reenviarCodigoValidacion(String email) {
        try {
            // Como siempre, Amazon nos pide la firma de seguridad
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