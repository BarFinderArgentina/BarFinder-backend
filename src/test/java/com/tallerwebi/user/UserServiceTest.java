package com.tallerwebi.user;

import com.tallerwebi.auth.AuthService;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.UserRegistrationRequestDTO;
import com.tallerwebi.shared.exception.EmailAlreadyExistsException;
import com.tallerwebi.shared.exception.UsernameAlreadyExistsException;
import com.tallerwebi.user.dto.UpdateProfileRequestDTO;
import com.tallerwebi.user.dto.UserResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private AuthService authServiceMock;

    @Mock
    private com.tallerwebi.reservation.ReservationRepository reservationRepositoryMock;

    @Mock
    private com.tallerwebi.branch.BranchRepository branchRepositoryMock;

    @Mock
    private com.tallerwebi.brand.BrandRepository brandRepositoryMock;

    @Mock
    private com.tallerwebi.branch.MenuRepository menuRepositoryMock;

    @Mock
    private com.tallerwebi.product.ProductRepository productRepositoryMock;

    @InjectMocks
    private UserServiceImpl userService;

    private UserRegistrationRequestDTO baseData;

    @BeforeEach
    public void init() {
        baseData = new UserRegistrationRequestDTO();
        baseData.setEmail("test@test.com");
        baseData.setUsername("testuser");
        baseData.setPassword("123456");
        baseData.setName("Test Name");
        baseData.setBirthDate("1995-05-15");
    }

    @Test
    public void testRegisterCustomerSuccessfully() {
        when(userRepositoryMock.findByEmail(baseData.getEmail())).thenReturn(null);
        when(userRepositoryMock.findByUsername(baseData.getUsername())).thenReturn(null);
        when(authServiceMock.signUp(baseData.getUsername(), baseData.getEmail(), baseData.getName(), baseData.getPassword(), "ROLE_CLIENTE"))
                .thenReturn("simulated-cognito-id");

        UserResponseDTO response = userService.registerCustomer(baseData);

        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(userRepositoryMock, times(1)).save(captor.capture());

        Customer savedUser = captor.getValue();
        assertEquals("test@test.com", savedUser.getEmail());
        assertEquals("testuser", savedUser.getUsername());
        assertNotNull(response);
    }

    @Test
    public void testRegisterCustomerThrowsEmailAlreadyExists() {
        when(userRepositoryMock.findByEmail(baseData.getEmail())).thenReturn(new Customer());

        assertThrows(EmailAlreadyExistsException.class, () -> userService.registerCustomer(baseData));
    }

    @Test
    public void testRegisterCustomerThrowsUsernameAlreadyExists() {
        when(userRepositoryMock.findByEmail(baseData.getEmail())).thenReturn(null);
        when(userRepositoryMock.findByUsername(baseData.getUsername())).thenReturn(new Customer());

        assertThrows(UsernameAlreadyExistsException.class, () -> userService.registerCustomer(baseData));
    }

    @Test
    public void testRegisterOwnerSuccessfully() {
        baseData.setCuit("20-12345678-9");
        baseData.setCompanyName("Bar Company");
        baseData.setTaxStatus("RI");
        baseData.setCbu("0000000000000");
        baseData.setIdFrontUrl("front.jpg");
        baseData.setIdBackUrl("back.jpg");
        baseData.setBylawsUrl("bylaws.pdf");

        when(userRepositoryMock.findByEmail(baseData.getEmail())).thenReturn(null);
        when(userRepositoryMock.findByUsername(baseData.getUsername())).thenReturn(null);
        when(authServiceMock.signUp(any(), any(), any(), any(), eq("ROLE_BAR")))
                .thenReturn("cognito-owner-id");

        UserResponseDTO response = userService.registerOwner(baseData);

        ArgumentCaptor<Owner> captor = ArgumentCaptor.forClass(Owner.class);
        verify(userRepositoryMock).save(captor.capture());

        Owner savedOwner = captor.getValue();
        assertEquals("20-12345678-9", savedOwner.getCuit());
        assertEquals("Bar Company", response.getCompanyName());
    }

    @Test
    public void testRegisterManagerSuccessfully() {
        baseData.setCuil("20-87654321-9");

        when(userRepositoryMock.findByEmail(baseData.getEmail())).thenReturn(null);
        when(userRepositoryMock.findByUsername(baseData.getUsername())).thenReturn(null);
        when(authServiceMock.signUp(any(), any(), any(), any(), eq("ROLE_ENCARGADO")))
                .thenReturn("cognito-manager-id");

        UserResponseDTO response = userService.registerManager(baseData);

        ArgumentCaptor<Manager> captor = ArgumentCaptor.forClass(Manager.class);
        verify(userRepositoryMock).save(captor.capture());

        Manager savedManager = captor.getValue();
        assertEquals("20-87654321-9", savedManager.getCuil());
        assertEquals("20-87654321-9", response.getCuil());
    }

    @Test
    public void testLoginSuccessfullyWithEmail() {
        LoginRequestDTO loginReq = new LoginRequestDTO("test@test.com", "pass123");

        AuthenticationResultType authResult = AuthenticationResultType.builder()
                .accessToken("access-123")
                .idToken("id-123")
                .refreshToken("refresh-123")
                .expiresIn(3600)
                .tokenType("Bearer")
                .build();

        when(authServiceMock.initiateAuth("test@test.com", "pass123")).thenReturn(authResult);

        Customer customer = new Customer();
        customer.setId(UUID.randomUUID());
        customer.setEmail("test@test.com");
        customer.setFullName("Test");

        when(userRepositoryMock.findByEmail("test@test.com")).thenReturn(customer);

        LoginResponseDTO response = userService.login(loginReq);

        assertNotNull(response);
        assertEquals("access-123", response.getAccessToken());
    }

    @Test
    public void testLoginSuccessfullyWithUsernameFallback() {
        LoginRequestDTO loginReq = new LoginRequestDTO("testuser", "pass123");

        AuthenticationResultType authResult = AuthenticationResultType.builder()
                .accessToken("access-123")
                .build();

        when(authServiceMock.initiateAuth("testuser", "pass123")).thenReturn(authResult);
        when(userRepositoryMock.findByEmail("testuser")).thenReturn(null);

        Customer customer = new Customer();
        customer.setId(UUID.randomUUID());
        customer.setEmail("test@test.com");
        customer.setUsername("testuser");

        when(userRepositoryMock.findByUsername("testuser")).thenReturn(customer);

        LoginResponseDTO response = userService.login(loginReq);
        assertNotNull(response);
    }

    @Test
    public void testLoginUserNotFoundThrowsException() {
        LoginRequestDTO loginReq = new LoginRequestDTO("nonexistent@test.com", "pass123");
        when(authServiceMock.initiateAuth(any(), any())).thenReturn(AuthenticationResultType.builder().build());
        when(userRepositoryMock.findByEmail("nonexistent@test.com")).thenReturn(null);

        assertThrows(com.tallerwebi.shared.exception.ResourceNotFoundException.class, () -> userService.login(loginReq));
    }

    @Test
    public void testFindByEmailAndGetProfileByEmail() {
        Customer customer = new Customer();
        customer.setId(UUID.randomUUID());
        customer.setEmail("test@test.com");

        when(userRepositoryMock.findByEmail("test@test.com")).thenReturn(customer);

        User found = userService.findByEmail("test@test.com");
        assertEquals(customer, found);

        UserResponseDTO profile = userService.getProfileByEmail("test@test.com");
        assertEquals("test@test.com", profile.getEmail());
    }

    @Test
    public void testGetProfileByEmailNotFoundThrows() {
        when(userRepositoryMock.findByEmail("unknown@test.com")).thenReturn(null);
        assertThrows(com.tallerwebi.shared.exception.ResourceNotFoundException.class, () -> userService.getProfileByEmail("unknown@test.com"));
    }

    @Test
    public void testUpdateProfileSuccess() {
        Customer customer = new Customer();
        customer.setId(UUID.randomUUID());
        customer.setEmail("test@test.com");
        customer.setUsername("olduser");

        when(userRepositoryMock.findByEmail("test@test.com")).thenReturn(customer);
        when(userRepositoryMock.findByUsername("newuser")).thenReturn(null);

        UpdateProfileRequestDTO updateReq = new UpdateProfileRequestDTO();
        updateReq.setName("New Name");
        updateReq.setUsername("newuser");
        updateReq.setBirthDate("2000-01-01");
        updateReq.setPhone("123456789");
        updateReq.setProfilePictureUrl("photo.jpg");

        UserResponseDTO updated = userService.updateProfile("test@test.com", updateReq);

        assertEquals("New Name", updated.getName());
        assertEquals("newuser", updated.getUsername());
        verify(userRepositoryMock).save(customer);
    }

    @Test
    public void testUpdateProfileOwnerPersistsFiscalFieldsAndPopulatesBrandId() {
        UUID brandId = UUID.randomUUID();
        Owner owner = new Owner();
        owner.setId(UUID.randomUUID());
        owner.setEmail("owner@bar.com");

        com.tallerwebi.brand.Brand brand = com.tallerwebi.brand.Brand.builder()
                .id(brandId)
                .name("Bar Brand")
                .owner(owner)
                .build();

        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);

        UpdateProfileRequestDTO updateReq = new UpdateProfileRequestDTO();
        updateReq.setCuit("30-71234567-8");
        updateReq.setCompanyName("Bar Brand S.R.L.");
        updateReq.setTaxStatus("Responsable Inscripto");
        updateReq.setCbu("0170099220000012345678");

        UserResponseDTO updated = userService.updateProfile("owner@bar.com", updateReq);

        assertEquals("30-71234567-8", owner.getCuit());
        assertEquals("Bar Brand S.R.L.", owner.getCompanyName());
        assertEquals("Responsable Inscripto", owner.getTaxStatus());
        assertEquals("0170099220000012345678", owner.getCbu());
        assertEquals("30-71234567-8", updated.getCuit());
        assertEquals("Bar Brand S.R.L.", updated.getCompanyName());
        assertEquals("Responsable Inscripto", updated.getTaxStatus());
        assertEquals("0170099220000012345678", updated.getCbu());
        assertEquals(brandId, updated.getBrandId());
        verify(userRepositoryMock).save(owner);
    }

    @Test
    public void testGetProfileOwnerWithoutBrandLeavesBrandIdNull() {
        Owner owner = new Owner();
        owner.setId(UUID.randomUUID());
        owner.setEmail("newowner@bar.com");

        when(userRepositoryMock.findByEmail("newowner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(null);

        UserResponseDTO profile = userService.getProfileByEmail("newowner@bar.com");
        assertNull(profile.getBrandId());
    }

    @Test
    public void testUpdateProfileManagerPersistsCuil() {
        Manager manager = new Manager();
        manager.setId(UUID.randomUUID());
        manager.setEmail("manager@bar.com");

        when(userRepositoryMock.findByEmail("manager@bar.com")).thenReturn(manager);

        UpdateProfileRequestDTO updateReq = new UpdateProfileRequestDTO();
        updateReq.setCuil("27-34567890-4");

        UserResponseDTO updated = userService.updateProfile("manager@bar.com", updateReq);

        assertEquals("27-34567890-4", manager.getCuil());
        assertEquals("27-34567890-4", updated.getCuil());
        verify(userRepositoryMock).save(manager);
    }

    @Test
    public void testUpdateProfileFutureBirthDateThrows() {
        Customer customer = new Customer();
        customer.setId(UUID.randomUUID());
        customer.setEmail("test@test.com");

        when(userRepositoryMock.findByEmail("test@test.com")).thenReturn(customer);

        UpdateProfileRequestDTO updateReq = new UpdateProfileRequestDTO();
        updateReq.setBirthDate("2099-01-01");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> userService.updateProfile("test@test.com", updateReq));
        assertEquals("Birth date cannot be in the future.", ex.getMessage());
    }

    @Test
    public void testUpdateProfileInvalidBirthDateFormatThrows() {
        Customer customer = new Customer();
        customer.setId(UUID.randomUUID());
        customer.setEmail("test@test.com");

        when(userRepositoryMock.findByEmail("test@test.com")).thenReturn(customer);

        UpdateProfileRequestDTO updateReq = new UpdateProfileRequestDTO();
        updateReq.setBirthDate("invalid-date");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> userService.updateProfile("test@test.com", updateReq));
        assertEquals("Invalid birth date format.", ex.getMessage());
    }

    @Test
    public void testUpdateProfileUsernameAlreadyTakenByAnotherUser() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        Customer customer = new Customer();
        customer.setId(id1);
        customer.setEmail("user1@test.com");

        Customer existing = new Customer();
        existing.setId(id2);
        existing.setUsername("takenuser");

        when(userRepositoryMock.findByEmail("user1@test.com")).thenReturn(customer);
        when(userRepositoryMock.findByUsername("takenuser")).thenReturn(existing);

        UpdateProfileRequestDTO updateReq = new UpdateProfileRequestDTO();
        updateReq.setUsername("takenuser");

        assertThrows(UsernameAlreadyExistsException.class, () -> userService.updateProfile("user1@test.com", updateReq));
    }

    @Test
    public void testDeleteCustomerCancelsFutureReservationsAnonymizesAndCallsCognito() {
        UUID custId = UUID.randomUUID();
        Customer customer = Customer.builder()
                .id(custId)
                .cognitoId("cog-cust-1")
                .email("cust@test.com")
                .username("cust_user")
                .fullName("Juan Customer")
                .phone("11223344")
                .birthDate(LocalDate.of(1995, 5, 10))
                .active(true)
                .deleted(false)
                .build();

        com.tallerwebi.reservation.Reservation futureRes = com.tallerwebi.reservation.Reservation.builder()
                .id(UUID.randomUUID())
                .customer(customer)
                .status(com.tallerwebi.reservation.ReservationStatus.CONFIRMED)
                .reservationDateTime(java.time.LocalDateTime.now().plusDays(1))
                .partySize(4)
                .build();

        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(reservationRepositoryMock.findByCustomer(customer)).thenReturn(java.util.List.of(futureRes));

        userService.deleteCurrentUser("cust@test.com");

        assertEquals(com.tallerwebi.reservation.ReservationStatus.CANCELLED, futureRes.getStatus());
        verify(reservationRepositoryMock).update(futureRes);
        assertTrue(customer.getDeleted());
        assertNotNull(customer.getDeletedAt());
        assertFalse(customer.getActive());
        assertEquals("deleted_" + custId + "@anonymized.local", customer.getEmail());
        assertNull(customer.getPhone());
        assertNull(customer.getBirthDate());
        verify(userRepositoryMock).save(customer);
        verify(authServiceMock).revokeAndDisableUser("cust_user", "cust@test.com");
    }

    @Test
    public void testDeleteOwnerBlockedWhenActiveBranchHasFutureReservation() {
        Owner owner = Owner.builder()
                .id(UUID.randomUUID())
                .email("owner@bar.com")
                .username("owner_bar")
                .active(true)
                .deleted(false)
                .build();
        com.tallerwebi.brand.Brand brand = com.tallerwebi.brand.Brand.builder()
                .id(UUID.randomUUID())
                .name("Brand")
                .owner(owner)
                .build();
        com.tallerwebi.branch.Branch branch = com.tallerwebi.branch.Branch.builder()
                .id(UUID.randomUUID())
                .name("Branch 1")
                .brand(brand)
                .deleted(false)
                .build();

        when(userRepositoryMock.findByEmail("owner@bar.com")).thenReturn(owner);
        when(brandRepositoryMock.findByOwner(owner)).thenReturn(brand);
        when(branchRepositoryMock.findByBrand(brand)).thenReturn(java.util.List.of(branch));
        when(reservationRepositoryMock.countFutureActiveByBranch(eq(branch), any())).thenReturn(1L);

        assertThrows(com.tallerwebi.shared.exception.ConflictException.class,
                () -> userService.deleteCurrentUser("owner@bar.com"));

        assertFalse(owner.getDeleted());
        verify(userRepositoryMock, never()).save(owner);
        verify(authServiceMock, never()).revokeAndDisableUser(any(), any());
    }

    @Test
    public void testResidualJwtForDeletedUserRejectedWithAccessDenied() {
        Customer deletedCustomer = Customer.builder()
                .id(UUID.randomUUID())
                .cognitoId("cog-del-1")
                .email("deleted_1@anonymized.local")
                .deleted(true)
                .build();

        org.springframework.security.oauth2.jwt.Jwt jwt = org.springframework.security.oauth2.jwt.Jwt.withTokenValue("tok")
                .header("alg", "none")
                .claim("sub", "cog-del-1")
                .claim("email", "old@test.com")
                .build();
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken(
                        jwt, java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CLIENTE"))));

        try {
            when(userRepositoryMock.findByCognitoId("cog-del-1")).thenReturn(deletedCustomer);

            assertThrows(org.springframework.security.access.AccessDeniedException.class,
                    () -> userService.getProfileByEmail("old@test.com"));
        } finally {
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
        }
    }
}
