package com.tallerwebi.user;

import com.tallerwebi.auth.AuthService;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.UserRegistrationRequestDTO;
import com.tallerwebi.branch.Branch;
import com.tallerwebi.branch.BranchRepository;
import com.tallerwebi.branch.Menu;
import com.tallerwebi.branch.MenuItem;
import com.tallerwebi.branch.MenuRepository;
import com.tallerwebi.branch.MenuSection;
import com.tallerwebi.brand.Brand;
import com.tallerwebi.brand.BrandRepository;
import com.tallerwebi.product.Product;
import com.tallerwebi.product.ProductRepository;
import com.tallerwebi.reservation.Reservation;
import com.tallerwebi.reservation.ReservationRepository;
import com.tallerwebi.reservation.ReservationStatus;
import com.tallerwebi.shared.SecurityUtils;
import com.tallerwebi.shared.exception.ConflictException;
import com.tallerwebi.shared.exception.EmailAlreadyExistsException;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import com.tallerwebi.shared.exception.UsernameAlreadyExistsException;
import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service("userService")
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final ReservationRepository reservationRepository;
    private final BranchRepository branchRepository;
    private final BrandRepository brandRepository;
    private final MenuRepository menuRepository;
    private final ProductRepository productRepository;

    public UserServiceImpl(UserRepository userRepository, AuthService authService) {
        this(userRepository, authService, null, null, null, null, null);
    }

    @Autowired
    public UserServiceImpl(
            UserRepository userRepository,
            AuthService authService,
            ReservationRepository reservationRepository,
            BranchRepository branchRepository,
            BrandRepository brandRepository,
            MenuRepository menuRepository,
            ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.authService = authService;
        this.reservationRepository = reservationRepository;
        this.branchRepository = branchRepository;
        this.brandRepository = brandRepository;
        this.menuRepository = menuRepository;
        this.productRepository = productRepository;
    }

    @Override
    public UserResponseDTO registerCustomer(UserRegistrationRequestDTO data) {
        validateUniqueEmailAndUsername(data.getEmail(), data.getUsername());

        String cognitoId = authService.signUp(data.getUsername(), data.getEmail(), data.getName(), data.getPassword(), "ROLE_CLIENTE");

        LocalDate birthDate = null;
        if (data.getBirthDate() != null && !data.getBirthDate().isBlank()) {
            try {
                birthDate = LocalDate.parse(data.getBirthDate());
            } catch (Exception ignored) {
                birthDate = null;
            }
        }

        Customer newCustomer = Customer.builder()
                .email(data.getEmail())
                .fullName(data.getName())
                .phone(data.getPhone())
                .username(data.getUsername())
                .birthDate(birthDate)
                .createdAt(LocalDate.now())
                .active(true)
                .deleted(false)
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
                .deleted(false)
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
                .deleted(false)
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
        if (user == null || Boolean.TRUE.equals(user.getDeleted())) {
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
        User user = userRepository.findByEmail(email);
        if (user != null && Boolean.TRUE.equals(user.getDeleted())) {
            return null;
        }
        return user;
    }

    @Override
    public UserResponseDTO getProfileByEmail(String email) {
        User user = resolveActiveAuthenticatedUser(email);
        return mapToResponseDTO(user);
    }

    @Override
    public UserResponseDTO updateProfile(String email, UpdateProfileRequestDTO data) {
        User user = resolveActiveAuthenticatedUser(email);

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

        if (user instanceof Owner owner) {
            if (data.getCuit() != null) {
                owner.setCuit(data.getCuit().trim());
            }
            if (data.getCompanyName() != null) {
                owner.setCompanyName(data.getCompanyName().trim());
            }
            if (data.getTaxStatus() != null) {
                owner.setTaxStatus(data.getTaxStatus().trim());
            }
            if (data.getCbu() != null) {
                owner.setCbu(data.getCbu().trim());
            }
        } else if (user instanceof Manager manager) {
            if (data.getCuil() != null) {
                manager.setCuil(data.getCuil().trim());
            }
        }

        userRepository.save(user);
        return mapToResponseDTO(user);
    }

    @Override
    @CacheEvict(value = "sucursales", allEntries = true)
    public void deleteCurrentUser(String email) {
        User user = resolveActiveAuthenticatedUser(email);

        String originalEmail = user.getEmail();
        String originalUsername = user.getUsername();
        LocalDateTime now = LocalDateTime.now();

        if (user instanceof Customer customer) {
            handleCustomerDeletion(customer, now);
        } else if (user instanceof Manager manager) {
            handleManagerDeletion(manager);
        } else if (user instanceof Owner owner) {
            handleOwnerDeletion(owner, now);
        }

        anonymizeAndSoftDeleteUser(user, now);
        userRepository.save(user);

        authService.revokeAndDisableUser(originalUsername, originalEmail);
    }

    private User resolveActiveAuthenticatedUser(String email) {
        String currentSub = SecurityUtils.getCurrentUserSub();
        if (currentSub != null && !currentSub.isBlank()) {
            User userBySub = userRepository.findByCognitoId(currentSub);
            if (userBySub != null && Boolean.TRUE.equals(userBySub.getDeleted())) {
                throw new AccessDeniedException("Access denied: User account has been deleted.");
            }
        }

        User user = email != null ? userRepository.findByEmail(email) : null;
        if (user == null && currentSub != null && !currentSub.isBlank()) {
            user = userRepository.findByCognitoId(currentSub);
        }
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }
        if (Boolean.TRUE.equals(user.getDeleted())) {
            throw new AccessDeniedException("Access denied: User account has been deleted.");
        }
        SecurityUtils.assertUserMatchesCurrentSub(user);
        return user;
    }

    private void handleCustomerDeletion(Customer customer, LocalDateTime now) {
        if (reservationRepository == null) {
            return;
        }
        List<Reservation> reservations = reservationRepository.findByCustomer(customer);
        for (Reservation reservation : reservations) {
            boolean isActiveStatus = reservation.getStatus() == ReservationStatus.PENDING
                    || reservation.getStatus() == ReservationStatus.CONFIRMED;
            boolean isFuture = reservation.getReservationDateTime() != null
                    && reservation.getReservationDateTime().isAfter(now);
            if (isActiveStatus && isFuture) {
                reservation.setStatus(ReservationStatus.CANCELLED);
                reservationRepository.update(reservation);
            }
        }
    }

    private void handleManagerDeletion(Manager manager) {
        if (branchRepository == null) {
            return;
        }
        List<Branch> managedBranches = branchRepository.findByManager(manager);
        for (Branch branch : managedBranches) {
            branch.setManager(null);
            branchRepository.update(branch);
        }
    }

    private void handleOwnerDeletion(Owner owner, LocalDateTime now) {
        if (brandRepository == null || branchRepository == null) {
            return;
        }
        Brand brand = brandRepository.findByOwner(owner);
        if (brand == null) {
            return;
        }
        List<Branch> activeBranches = branchRepository.findByBrand(brand);

        if (reservationRepository != null) {
            for (Branch branch : activeBranches) {
                if (!Boolean.TRUE.equals(branch.getDeleted())
                        && reservationRepository.countFutureActiveByBranch(branch, now) > 0) {
                    throw new ConflictException(
                            "Cannot delete owner account: branch '" + branch.getName()
                                    + "' has future pending or confirmed reservations.");
                }
            }
        }

        Map<UUID, List<Menu>> menusByBranch = new HashMap<>();
        if (menuRepository != null) {
            for (Branch branch : activeBranches) {
                if (!Boolean.TRUE.equals(branch.getDeleted())) {
                    menusByBranch.put(branch.getId(), menuRepository.findByBranchId(branch.getId()));
                }
            }
        }

        List<Product> activeProducts = productRepository != null
                ? productRepository.findByBrand(brand)
                : Collections.emptyList();
        Map<UUID, List<MenuItem>> itemsByProduct = new HashMap<>();
        if (productRepository != null) {
            for (Product product : activeProducts) {
                itemsByProduct.put(product.getId(), productRepository.findMenuItemsByProduct(product));
            }
        }

        for (Branch branch : activeBranches) {
            if (!Boolean.TRUE.equals(branch.getDeleted())) {
                branch.setDeleted(true);
                branch.setManager(null);
                branchRepository.update(branch);

                List<Menu> menus = menusByBranch.getOrDefault(branch.getId(), Collections.emptyList());
                for (Menu menu : menus) {
                    menu.setDeleted(true);
                    menu.setIsActive(false);
                    if (menu.getSections() != null) {
                        for (MenuSection section : menu.getSections()) {
                            if (section.getItems() != null) {
                                for (MenuItem item : section.getItems()) {
                                    item.setActive(false);
                                    item.setAvailable(false);
                                    menuRepository.updateItem(item);
                                }
                            }
                        }
                    }
                    menuRepository.update(menu);
                }
            }
        }

        if (productRepository != null) {
            for (Product product : activeProducts) {
                product.setDeleted(true);
                productRepository.update(product);

                for (MenuItem item : itemsByProduct.getOrDefault(product.getId(), Collections.emptyList())) {
                    item.setActive(false);
                    item.setAvailable(false);
                    branchRepository.updateMenuItem(item);
                }
            }
        }
    }

    private void anonymizeAndSoftDeleteUser(User user, LocalDateTime now) {
        String token = user.getId() != null ? user.getId().toString() : UUID.randomUUID().toString();
        user.setDeleted(true);
        user.setDeletedAt(now);
        user.setActive(false);
        user.setEmail("deleted_" + token + "@anonymized.local");
        user.setUsername("deleted_" + token);
        user.setFullName("Deleted User");
        user.setPhone(null);
        user.setProfilePictureUrl(null);
        user.setPassword(null);

        if (user instanceof Customer customer) {
            customer.setBirthDate(null);
        } else if (user instanceof Owner owner) {
            owner.setCuit(null);
            owner.setCompanyName(null);
            owner.setTaxStatus(null);
            owner.setCbu(null);
            owner.setIdFrontUrl(null);
            owner.setIdBackUrl(null);
            owner.setBylawsUrl(null);
        } else if (user instanceof Manager manager) {
            manager.setCuil(null);
            manager.setContactPhone(null);
        }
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
            if (brandRepository != null) {
                Brand brand = brandRepository.findByOwner(owner);
                if (brand != null) {
                    dto.setBrandId(brand.getId());
                }
            }
        } else if (user instanceof Manager manager) {
            dto.setCuil(manager.getCuil());
        }
        return dto;
    }
}
