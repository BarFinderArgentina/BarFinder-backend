package com.tallerwebi.auth;

import com.tallerwebi.auth.dto.LoginRequestDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoginRequestDTOTest {

    @Test
    public void testLoginRequestDTOGettersYSetters() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("usuario@barfinder.com");
        dto.setPassword("Password123!");

        assertEquals("usuario@barfinder.com", dto.getEmail());
        assertEquals("Password123!", dto.getPassword());
    }

    @Test
    public void testLoginRequestDTOConstructorConParametros() {
        LoginRequestDTO dto = new LoginRequestDTO("dueno@barfinder.com", "BarPassword123!");

        assertEquals("dueno@barfinder.com", dto.getEmail());
        assertEquals("BarPassword123!", dto.getPassword());
    }
}
