package com.tallerwebi.auth;

/**
 * Servicio para la gestión de recuperación de contraseñas.
 */
public interface PasswordResetService {

    /**
     * Busca al usuario por email, genera un token UUID, lo persiste y simula el envío del correo de recuperación.
     *
     * @param email Email del usuario que solicita la recuperación.
     */
    void createPasswordResetTokenForUser(String email);

    /**
     * Valida si un token existe y no está expirado.
     *
     * @param token Token de recuperación a validar.
     * @return true si el token es válido y vigente, false en caso contrario.
     */
    boolean validatePasswordResetToken(String token);

    /**
     * Valida el token y restablece la contraseña del usuario.
     *
     * @param token       Token de recuperación.
     * @param newPassword Nueva contraseña en texto plano.
     */
    void resetPassword(String token, String newPassword);
}
