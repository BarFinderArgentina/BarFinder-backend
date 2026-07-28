package com.tallerwebi.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
public class ServicioAutenticacionCognitoTest {

    @Mock
    private CognitoIdentityProviderClient cognitoClientMock;

    private ServicioAutenticacionCognitoImpl servicioAutenticacion;

    private final String userPoolId = "us-east-2_VC8Y8bmH6";
    private final String clientId = "2khbg32qg25k008sjd0lavj9dc";
    private final String clientSecret = "ae097el5itab5gf8t699qhqk7dj80t3ur3qgi23tct4gsjkh061";
    private final String awsRegion = "us-east-2";

    @BeforeEach
    public void setUp() {
        servicioAutenticacion = new ServicioAutenticacionCognitoImpl(
                cognitoClientMock,
                userPoolId,
                clientId,
                clientSecret,
                awsRegion
        );
    }

    @Test
    public void testSignUpCalculaSecretHashYEnviaAtributosObligatorios() {
        SignUpResponse mockResponse = SignUpResponse.builder().userSub("user-sub-uuid-1234").build();
        when(cognitoClientMock.signUp(any(SignUpRequest.class))).thenReturn(mockResponse);

        String username = "usuarioTest";
        String email = "test@barfinder.com";
        String name = "Juan Perez";
        String password = "Password123!";

        String cognitoId = servicioAutenticacion.signUp(username, email, name, password, "ROLE_CLIENTE");

        assertEquals("user-sub-uuid-1234", cognitoId);

        ArgumentCaptor<SignUpRequest> captor = ArgumentCaptor.forClass(SignUpRequest.class);
        verify(cognitoClientMock, times(1)).signUp(captor.capture());

        SignUpRequest requestEnviado = captor.getValue();
        assertEquals(clientId, requestEnviado.clientId());
        assertEquals(username, requestEnviado.username());

        // Verificar el Secret Hash generado usando HMAC-SHA256
        String expectedHash = calcularSecretHashEsperado(username, clientId, clientSecret);
        assertEquals(expectedHash, requestEnviado.secretHash());

        // Verificar atributos obligatorios email y name
        boolean tieneEmail = requestEnviado.userAttributes().stream()
                .anyMatch(attr -> "email".equals(attr.name()) && email.equals(attr.value()));
        boolean tieneName = requestEnviado.userAttributes().stream()
                .anyMatch(attr -> "name".equals(attr.name()) && name.equals(attr.value()));

        assertTrue(tieneEmail, "Debe contener el atributo email");
        assertTrue(tieneName, "Debe contener el atributo obligatorio name");
    }

    @Test
    public void testInitiateAuthEjecutaUserPasswordAuthConSecretHash() {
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

        AuthenticationResultType result = servicioAutenticacion.initiateAuth(username, password);

        assertNotNull(result);
        assertEquals("mock-access-token", result.accessToken());

        ArgumentCaptor<InitiateAuthRequest> captor = ArgumentCaptor.forClass(InitiateAuthRequest.class);
        verify(cognitoClientMock, times(1)).initiateAuth(captor.capture());

        InitiateAuthRequest requestEnviado = captor.getValue();
        assertEquals(AuthFlowType.USER_PASSWORD_AUTH, requestEnviado.authFlow());
        assertEquals(clientId, requestEnviado.clientId());
        assertEquals(username, requestEnviado.authParameters().get("USERNAME"));
        assertEquals(password, requestEnviado.authParameters().get("PASSWORD"));

        String expectedHash = calcularSecretHashEsperado(username, clientId, clientSecret);
        assertEquals(expectedHash, requestEnviado.authParameters().get("SECRET_HASH"));
    }

    private String calcularSecretHashEsperado(String username, String clientId, String clientSecret) {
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
}
