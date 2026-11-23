package com.tallerwebi.user;

import com.tallerwebi.auth.AuthService;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.UserRegistrationRequestDTO;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.shared.exception.EmailAlreadyExistsException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UsernameAlreadyExistsException;
import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Service("userService")
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuthService authService;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Override
    public UserResponseDTO registerCustomer(UserRegistrationRequestDTO data) {
        validateUniqueEmailAndUsername(data.getEmail(), data.getUsername());

        String cognitoId = authService.signUp(data.getUsername(), data.getEmail(), data.getName(), data.getPassword(), "ROLE_CLIENTE");

        LocalDate birthDate = null;
        if (data.getBirthDate() != null && !data.getBirthDate().isBlank()) {
            try {
                birthDate = LocalDate.parse(data.getBirthDate());
            } catch (Exception ignored) {}
        }

        Customer newCustomer = Customer.builder()
                .email(data.getEmail())
                .fullName(data.getName())
                .phone(data.getPhone())
                .username(data.getUsername())
                .birthDate(birthDate)
                .createdAt(LocalDate.now())
                .active(true)
                .cognitoId(cognitoId)
                .build();

        userRepository.save(newCustomer);
        return mapToResponseDTO(newCustomer);
    }

    @Override
    public UserResponseDTO registerOwner(UserRegistrationRequestDTO data) {
        validateUniqueEmailAndUsername(data.getEmail(), data.getUsername());

        String username = (data.getUsername() != null && !data.getUsername().isBlank()) ? data.getUsername().trim() : null;
        String cognitoId = authService.signUp(username, data.getEmail(), data.getName(), data.getPassword(), "ROLE_BAR");

        Owner newOwner = Owner.builder()
                .email(data.getEmail())
                .username(username)
                .cognitoId(cognitoId)
                .fullName(data.getName())
                .phone(data.getPhone())
                .cuit(data.getCuit())
                .companyName(data.getCompanyName())
                .taxStatus(data.getTaxStatus())
                .cbu(data.getCbu())
                .idFrontUrl(data.getIdFrontUrl())
                .idBackUrl(data.getIdBackUrl())
                .bylawsUrl(data.getBylawsUrl())
                .createdAt(LocalDate.now())
                .active(true)
                .build();

        userRepository.save(newOwner);
        return mapToResponseDTO(newOwner);
    }

    @Override
    public UserResponseDTO registerManager(UserRegistrationRequestDTO data) {
        validateUniqueEmailAndUsername(data.getEmail(), data.getUsername());

        String username = (data.getUsername() != null && !data.getUsername().isBlank()) ? data.getUsername().trim() : null;
        String cognitoId = authService.signUp(username, data.getEmail(), data.getName(), data.getPassword(), "ROLE_ENCARGADO");

        Manager newManager = Manager.builder()
                .email(data.getEmail())
                .username(username)
                .cognitoId(cognitoId)
                .fullName(data.getName())
                .phone(data.getPhone())
                .cuil(data.getCuil())
                .contactPhone(data.getPhone())
                .createdAt(LocalDate.now())
                .active(true)
                .build();

        userRepository.save(newManager);
        return mapToResponseDTO(newManager);
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO data) {
        AuthenticationResultType authResult = authService.initiateAuth(data.getEmail(), data.getPassword());

        User user = userRepository.findByEmail(data.getEmail());
        if (user == null) {
            user = userRepository.findByUsername(data.getEmail());
        }
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email or username: " + data.getEmail());
        }

        UserResponseDTO userDTO = mapToResponseDTO(user);

        return new LoginResponseDTO(
                authResult.accessToken(),
                authResult.idToken(),
                authResult.refreshToken(),
                authResult.expiresIn(),
                authResult.tokenType(),
                userDTO
        );
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public UserResponseDTO getProfileByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);
        return mapToResponseDTO(user);
    }

    @Override
    public UserResponseDTO updateProfile(String email, UpdateProfileRequestDTO data) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);

        if (data.getUsername() != null && !data.getUsername().isBlank()) {
            String newUsername = data.getUsername().trim();
            User existingUser = userRepository.findByUsername(newUsername);
            if (existingUser != null && !existingUser.getId().equals(user.getId())) {
                throw new UsernameAlreadyExistsException();
            }
            user.setUsername(newUsername);
        }

        if (data.getBirthDate() != null && !data.getBirthDate().isBlank()) {
            try {
                LocalDate birthDate = LocalDate.parse(data.getBirthDate().trim());
                if (birthDate.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException("Birth date cannot be in the future.");
                }
                if (user instanceof Customer customer) {
                    customer.setBirthDate(birthDate);
                }
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid birth date format.");
            }
        }

        if (data.getName() != null && !data.getName().isBlank()) {
            user.setFullName(data.getName().trim());
        }
        if (data.getPhone() != null) {
            user.setPhone(data.getPhone().trim());
        }
        String newPhoto = data.getProfilePictureUrl();
        if (newPhoto != null) {
            user.setProfilePictureUrl(newPhoto.trim());
        }

        userRepository.save(user);
        return mapToResponseDTO(user);
    }

    private void validateUniqueEmailAndUsername(String email, String username) {
        if (userRepository.findByEmail(email) != null) {
            throw new EmailAlreadyExistsException();
        }
        if (username != null && userRepository.findByUsername(username) != null) {
            throw new UsernameAlreadyExistsException();
        }
    }

    private UserResponseDTO mapToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getFullName());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        dto.setProfilePictureUrl(user.getProfilePictureUrl());
        if (user instanceof Customer customer) {
            if (customer.getBirthDate() != null) {
                dto.setBirthDate(customer.getBirthDate().toString());
            }
        } else if (user instanceof Owner owner) {
            dto.setCuit(owner.getCuit());
            dto.setCompanyName(owner.getCompanyName());
            dto.setTaxStatus(owner.getTaxStatus());
            dto.setCbu(owner.getCbu());
        } else if (user instanceof Manager manager) {
            dto.setCuil(manager.getCuil());
        }
        return dto;
    }
}
