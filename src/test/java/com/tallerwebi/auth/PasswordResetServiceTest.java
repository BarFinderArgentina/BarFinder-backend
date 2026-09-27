package com.tallerwebi.auth;

import com.tallerwebi.user.Customer;
import com.tallerwebi.user.User;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PasswordResetServiceTest {

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private PasswordResetTokenRepository tokenRepositoryMock;

    @Mock
    private PasswordEncoder passwordEncoderMock;

    @InjectMocks
    private PasswordResetServiceImpl passwordResetService;

    private User testUser;
    private String userEmail;

    @BeforeEach
    public void setUp() {
        userEmail = "usuario@barfinder.com";
        testUser = Customer.builder()
                .id(UUID.randomUUID())
                .email(userEmail)
                .fullName("Usuario Test")
                .password("oldPasswordEncoded")
                .build();
    }

    @Test
    public void testCreatePasswordResetTokenForUser_Exitoso() {
        when(userRepositoryMock.findByEmail(userEmail)).thenReturn(testUser);
        doThrow(new RuntimeException("Clean error")).when(tokenRepositoryMock).deleteByUser(testUser);

        passwordResetService.createPasswordResetTokenForUser(userEmail);

        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepositoryMock, times(1)).save(tokenCaptor.capture());

        PasswordResetToken savedToken = tokenCaptor.getValue();
        assertNotNull(savedToken);
        assertNotNull(savedToken.getToken());
        assertEquals(testUser, savedToken.getUser());
        assertFalse(savedToken.isExpired());
    }

    @Test
    public void testCreatePasswordResetTokenForUser_EmailInexistente() {
        when(userRepositoryMock.findByEmail("inexistente@barfinder.com")).thenReturn(null);

        passwordResetService.createPasswordResetTokenForUser("inexistente@barfinder.com");

        verify(tokenRepositoryMock, never()).save(any());
    }

    @Test
    public void testValidatePasswordResetToken_NullOrEmpty() {
        assertFalse(passwordResetService.validatePasswordResetToken(null));
        assertFalse(passwordResetService.validatePasswordResetToken("   "));
    }

    @Test
    public void testValidatePasswordResetToken_TokenValido() {
        String tokenStr = UUID.randomUUID().toString();
        PasswordResetToken token = PasswordResetToken.builder()
                .token(tokenStr)
                .user(testUser)
                .expiryDate(LocalDateTime.now().plusHours(1))
                .build();

        when(tokenRepositoryMock.findByToken(tokenStr)).thenReturn(Optional.of(token));

        boolean isValid = passwordResetService.validatePasswordResetToken(tokenStr);

        assertTrue(isValid);
    }

    @Test
    public void testValidatePasswordResetToken_TokenExpirado() {
        String tokenStr = UUID.randomUUID().toString();
        PasswordResetToken expiredToken = PasswordResetToken.builder()
                .token(tokenStr)
                .user(testUser)
                .expiryDate(LocalDateTime.now().minusHours(1))
                .build();

        when(tokenRepositoryMock.findByToken(tokenStr)).thenReturn(Optional.of(expiredToken));

        boolean isValid = passwordResetService.validatePasswordResetToken(tokenStr);

        assertFalse(isValid);
    }

    @Test
    public void testValidatePasswordResetToken_TokenInexistente() {
        when(tokenRepositoryMock.findByToken("token-inexistente")).thenReturn(Optional.empty());

        boolean isValid = passwordResetService.validatePasswordResetToken("token-inexistente");

        assertFalse(isValid);
    }

    @Test
    public void testResetPassword_Exitoso() {
        String tokenStr = UUID.randomUUID().toString();
        String newPassword = "NewPassword123!";
        String newPasswordEncoded = "encodedNewPassword123";

        PasswordResetToken validToken = PasswordResetToken.builder()
                .token(tokenStr)
                .user(testUser)
                .expiryDate(LocalDateTime.now().plusHours(2))
                .build();

        when(tokenRepositoryMock.findByToken(tokenStr)).thenReturn(Optional.of(validToken));
        when(passwordEncoderMock.encode(newPassword)).thenReturn(newPasswordEncoded);

        passwordResetService.resetPassword(tokenStr, newPassword);

        assertEquals(newPasswordEncoded, testUser.getPassword());
        verify(userRepositoryMock, times(1)).save(testUser);
        verify(tokenRepositoryMock, times(1)).delete(validToken);
    }

    @Test
    public void testResetPassword_TokenExpirado_LanzaExcepcion() {
        String tokenStr = UUID.randomUUID().toString();
        PasswordResetToken expiredToken = PasswordResetToken.builder()
                .token(tokenStr)
                .user(testUser)
                .expiryDate(LocalDateTime.now().minusHours(2))
                .build();

        when(tokenRepositoryMock.findByToken(tokenStr)).thenReturn(Optional.of(expiredToken));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            passwordResetService.resetPassword(tokenStr, "NewPassword123!");
        });

        assertTrue(exception.getMessage().contains("expirado"));
        verify(userRepositoryMock, never()).save(any());
        verify(tokenRepositoryMock, never()).delete(any());
    }
}
