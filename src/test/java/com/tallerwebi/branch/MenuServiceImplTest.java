package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.CreateMenuRequestDTO;
import com.tallerwebi.branch.dto.CreateMenuSectionRequestDTO;
import com.tallerwebi.branch.dto.MenuDTO;
import com.tallerwebi.branch.dto.MenuSectionDTO;
import com.tallerwebi.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.user.Manager;
import com.tallerwebi.user.Owner;
import org.junit.jupiter.api.AfterEach;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MenuServiceImplTest {

    @Mock
    private MenuRepository menuRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private MenuServiceImpl menuService;

    private UUID branchId;
    private static final String OWNER_SUB = "owner-sub-123";
    private static final String MANAGER_SUB = "manager-sub-456";

    private Branch branch;
    private Owner owner;
    private Manager manager;
    private Brand brand;

    @BeforeEach
    void setUp() {
        branchId = UUID.randomUUID();
        owner = Owner.builder().id(UUID.randomUUID()).cognitoId(OWNER_SUB).email("owner@bar.com").build();
        manager = Manager.builder().id(UUID.randomUUID()).cognitoId(MANAGER_SUB).email("manager@bar.com").build();
        brand = Brand.builder().id(UUID.randomUUID()).name("Brand Test").owner(owner).build();
        authenticateAs(OWNER_SUB, "owner@bar.com");
        branch = Branch.builder()
                .id(branchId)
                .name("Branch Test")
                .establishmentType(EstablishmentType.RESTAURANT)
                .brand(brand)
                .manager(manager)
                .build();
    }

    @Test
    void testCreateMenu_Success() {
        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder()
                .name("Menú Almuerzo")
                .isActive(true)
                .startTime(LocalTime.of(12, 0))
                .endTime(LocalTime.of(16, 0))
                .build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.save(any(Menu.class))).thenAnswer(invocation -> {
            Menu m = invocation.getArgument(0);
            m.setId(UUID.randomUUID());
            return m;
        });

        MenuDTO result = menuService.createMenu(branchId, req);

        assertNotNull(result);
        assertEquals("Menú Almuerzo", result.getName());
        assertTrue(result.getIsActive());
        assertEquals(branchId, result.getBranchId());
        verify(menuRepository, times(1)).save(any(Menu.class));
    }

    @Test
    void testCreateMenu_BranchNotFound() {
        when(branchRepository.findById(branchId)).thenReturn(null);

        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder().name("Test").build();

        assertThrows(ResourceNotFoundException.class, () -> menuService.createMenu(branchId, req));
        verify(menuRepository, never()).save(any(Menu.class));
    }

    @Test
    void testAddSection_Success() {
        UUID menuId = UUID.randomUUID();
        Menu menu = Menu.builder()
                .id(menuId)
                .name("Menú Principal")
                .branch(branch)
                .build();

        CreateMenuSectionRequestDTO req = CreateMenuSectionRequestDTO.builder()
                .name("Entradas")
                .orderIndex(1)
                .build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findById(menuId)).thenReturn(Optional.of(menu));
        when(menuRepository.saveSection(any(MenuSection.class))).thenAnswer(invocation -> {
            MenuSection s = invocation.getArgument(0);
            s.setId(UUID.randomUUID());
            return s;
        });

        MenuSectionDTO result = menuService.addSection(branchId, menuId, req);

        assertNotNull(result);
        assertEquals("Entradas", result.getName());
        assertEquals(1, result.getOrderIndex());
        assertEquals(menuId, result.getMenuId());
    }

    @Test
    void testCreateMenu_ForeignUserIsDenied() {
        authenticateAs("attacker-sub-999", "attacker@evil.com");
        when(branchRepository.findById(branchId)).thenReturn(branch);

        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder().name("Hack").build();

        assertThrows(AccessDeniedException.class, () -> menuService.createMenu(branchId, req));
        verify(menuRepository, never()).save(any(Menu.class));
    }

    @Test
    void testCreateMenu_WithoutAuthenticationIsDenied() {
        SecurityContextHolder.clearContext();
        when(branchRepository.findById(branchId)).thenReturn(branch);

        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder().name("Hack").build();

        assertThrows(AccessDeniedException.class, () -> menuService.createMenu(branchId, req));
        verify(menuRepository, never()).save(any(Menu.class));
    }

    @Test
    void testCreateMenu_AssignedManagerIsAllowed() {
        authenticateAs(MANAGER_SUB, "manager@bar.com");
        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.save(any(Menu.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder().name("Manager Menu").build();

        assertNotNull(menuService.createMenu(branchId, req));
        verify(menuRepository, times(1)).save(any(Menu.class));
    }

    @Test
    void testAddSection_ForeignUserIsDenied() {
        authenticateAs("attacker-sub-999", "attacker@evil.com");
        when(branchRepository.findById(branchId)).thenReturn(branch);

        CreateMenuSectionRequestDTO req = CreateMenuSectionRequestDTO.builder().name("Hack").build();

        assertThrows(AccessDeniedException.class, () -> menuService.addSection(branchId, UUID.randomUUID(), req));
        verify(menuRepository, never()).saveSection(any(MenuSection.class));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String subject, String email) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(subject)
                .claim("email", email)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, java.util.List.of()));
    }

    @Test
    void testGetActiveMenus_FiltersCorrectly() {
        Menu activeMenu = Menu.builder()
                .id(UUID.randomUUID())
                .name("Active All Day")
                .isActive(true)
                .branch(branch)
                .sections(new ArrayList<>())
                .build();

        Menu inactiveMenu = Menu.builder()
                .id(UUID.randomUUID())
                .name("Inactive Menu")
                .isActive(false)
                .branch(branch)
                .sections(new ArrayList<>())
                .build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findByBranchId(branchId)).thenReturn(List.of(activeMenu, inactiveMenu));

        List<MenuDTO> result = menuService.getActiveMenusByBranch(branchId);

        assertEquals(1, result.size());
        assertEquals("Active All Day", result.get(0).getName());
    }

    @Test
    void testGetMenusByBranch_OwnerSeesAllMenus() {
        authenticateAs(OWNER_SUB, "owner@bar.com");
        Menu active = Menu.builder().id(UUID.randomUUID()).name("Activo").isActive(true).branch(branch).build();
        Menu inactive = Menu.builder().id(UUID.randomUUID()).name("Inactivo").isActive(false).branch(branch).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findByBranchId(branchId)).thenReturn(List.of(active, inactive));

        List<MenuDTO> result = menuService.getMenusByBranch(branchId);
        assertEquals(2, result.size());
    }

    @Test
    void testGetMenusByBranch_UnauthenticatedOrCustomerSeesOnlyActiveMenus() {
        SecurityContextHolder.clearContext();
        Menu active = Menu.builder().id(UUID.randomUUID()).name("Activo").isActive(true).branch(branch).build();
        Menu inactive = Menu.builder().id(UUID.randomUUID()).name("Inactivo").isActive(false).branch(branch).build();

        when(branchRepository.findById(branchId)).thenReturn(branch);
        when(menuRepository.findByBranchId(branchId)).thenReturn(List.of(active, inactive));

        List<MenuDTO> result = menuService.getMenusByBranch(branchId);
        assertEquals(1, result.size());
        assertEquals("Activo", result.get(0).getName());
    }
}
