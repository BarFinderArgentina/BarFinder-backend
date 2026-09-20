package com.tallerwebi.user;

import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;

public interface UserService {
    UserResponseDTO registerCustomer(RegistroUsuarioRequestDTO data);
    UserResponseDTO registerOwner(RegistroUsuarioRequestDTO data);
    UserResponseDTO registerManager(RegistroUsuarioRequestDTO data);
    LoginResponseDTO login(LoginRequestDTO data);
    User findByEmail(String email);
    UserResponseDTO getProfileByEmail(String email);
    UserResponseDTO updateProfile(String email, UpdateProfileRequestDTO data);
}
