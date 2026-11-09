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
    private Branch branch;

    @BeforeEach
    void setUp() {
        branchId = UUID.randomUUID();
        branch = Branch.builder()
                .id(branchId)
                .name("Branch Test")
                .establishmentType(EstablishmentType.RESTAURANT)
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
}
