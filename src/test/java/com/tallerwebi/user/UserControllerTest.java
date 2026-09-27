package com.tallerwebi.user;

import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserService userServiceMock;

    @Mock
    private Jwt jwtMock;

    @InjectMocks
    private UserController userController;

    @Test
    public void testGetMyProfileSuccess() {
        when(jwtMock.getClaimAsString("email")).thenReturn("user@test.com");
        UserResponseDTO profileDTO = new UserResponseDTO();
        profileDTO.setEmail("user@test.com");

        when(userServiceMock.getProfileByEmail("user@test.com")).thenReturn(profileDTO);

        ResponseEntity<UserResponseDTO> response = userController.getMyProfile(jwtMock);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("user@test.com", response.getBody().getEmail());
    }

    @Test
    public void testGetMyProfileNullJwt() {
        when(userServiceMock.getProfileByEmail(null)).thenThrow(new RuntimeException("User not found"));

        assertThrows(RuntimeException.class, () -> userController.getMyProfile(null));
    }

    @Test
    public void testUpdateMyProfileSuccess() {
        when(jwtMock.getClaimAsString("email")).thenReturn("user@test.com");

        UpdateProfileRequestDTO updateReq = new UpdateProfileRequestDTO();
        updateReq.setName("New Name");

        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setName("New Name");

        when(userServiceMock.updateProfile(eq("user@test.com"), any(UpdateProfileRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<?> response = userController.updateMyProfile(jwtMock, updateReq);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testUpdateMyProfileErrorHandling() {
        when(jwtMock.getClaimAsString("email")).thenReturn("user@test.com");
        when(userServiceMock.updateProfile(any(), any())).thenThrow(new RuntimeException("Update failed"));

        ResponseEntity<?> response = userController.updateMyProfile(jwtMock, new UpdateProfileRequestDTO());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
