package com.tallerwebi.user;

import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.UserRegistrationRequestDTO;
import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;

/**
 * Service interface for User domain operations.
 */
public interface UserService {

    UserResponseDTO registerCustomer(UserRegistrationRequestDTO data);

    UserResponseDTO registerOwner(UserRegistrationRequestDTO data);

    UserResponseDTO registerManager(UserRegistrationRequestDTO data);

    LoginResponseDTO login(LoginRequestDTO data);

    User findByEmail(String email);

    UserResponseDTO getProfileByEmail(String email);

    UserResponseDTO updateProfile(String email, UpdateProfileRequestDTO data);

    void deleteCurrentUser(String email);
}
