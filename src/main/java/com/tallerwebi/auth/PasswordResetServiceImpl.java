package com.tallerwebi.auth;

import com.tallerwebi.user.User;
import com.tallerwebi.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementación del servicio de recuperación de contraseña.
 */
@Service
@Transactional
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PasswordResetServiceImpl(UserRepository userRepository,
                                     PasswordResetTokenRepository tokenRepository,
                                     PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void createPasswordResetTokenForUser(String email) {
        User user = userRepository.findByEmail(email);

        // Para prevenir user enumeration, si el usuario no existe solo se registra un log y no se lanza excepción
        if (user == null) {
            LOGGER.warn("Solicitud de recuperación de contraseña recibida para email no registrado: {}", email);
            return;
        }

        // Eliminar tokens previos del usuario si existieran
        try {
            tokenRepository.deleteByUser(user);
        } catch (Exception e) {
            LOGGER.debug("No se encontraron tokens anteriores para eliminar o error en limpieza: {}", e.getMessage());
        }

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(24))
                .build();

        tokenRepository.save(resetToken);

        String resetUrl = "http://localhost:3000/reset-password?token=" + token;
        LOGGER.info("Simulación de envío de email a {}: {}", email, resetUrl);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean validatePasswordResetToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }

        Optional<PasswordResetToken> resetTokenOpt = tokenRepository.findByToken(token);
        if (resetTokenOpt.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = resetTokenOpt.get();
        return !resetToken.isExpired();
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        if (!validatePasswordResetToken(token)) {
            throw new IllegalArgumentException("Token de recuperación de contraseña inválido o expirado.");
        }

        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token no encontrado."));

        User user = resetToken.getUser();
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword);

        userRepository.save(user);
        tokenRepository.delete(resetToken);

        LOGGER.info("Contraseña restablecida exitosamente para el usuario: {}", user.getEmail());
    }
}
