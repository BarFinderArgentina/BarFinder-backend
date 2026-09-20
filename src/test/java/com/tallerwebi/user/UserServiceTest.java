package com.tallerwebi.user;

import com.tallerwebi.auth.ServicioAutenticacion;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.shared.exception.EmailAlreadyExistsException;
import com.tallerwebi.shared.exception.UsernameAlreadyExistsException;
import com.tallerwebi.user.dto.UserResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private ServicioAutenticacion servicioAutenticacionMock;

    @InjectMocks
    private UserServiceImpl userService;

    private RegistroUsuarioRequestDTO baseData;

    @BeforeEach
    public void init() {
        baseData = new RegistroUsuarioRequestDTO();
        baseData.setEmail("test@test.com");
        baseData.setUsername("testuser");
        baseData.setPassword("123456");
        baseData.setNombre("Test Name");
    }

    @Test
    public void testRegisterCustomerSuccessfully() {
        when(userRepositoryMock.findByEmail(baseData.getEmail())).thenReturn(null);
        when(userRepositoryMock.findByUsername(baseData.getUsername())).thenReturn(null);
        when(servicioAutenticacionMock.signUp(baseData.getUsername(), baseData.getEmail(), baseData.getNombre(), baseData.getPassword(), "ROLE_CLIENTE"))
                .thenReturn("simulated-cognito-id");

        UserResponseDTO response = userService.registerCustomer(baseData);

        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(userRepositoryMock, times(1)).save(captor.capture());

        Customer savedUser = captor.getValue();
        assertEquals("test@test.com", savedUser.getEmail());
        assertEquals("testuser", savedUser.getUsername());
        assertNotNull(response);
    }
}
