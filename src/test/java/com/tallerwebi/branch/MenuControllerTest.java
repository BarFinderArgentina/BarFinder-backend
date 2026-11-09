package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.CreateMenuRequestDTO;
import com.tallerwebi.branch.dto.CreateMenuSectionRequestDTO;
import com.tallerwebi.branch.dto.MenuDTO;
import com.tallerwebi.branch.dto.MenuSectionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MenuControllerTest {

    @Mock
    private MenuService menuService;

    @InjectMocks
    private MenuController menuController;

    private UUID branchId;
    private UUID menuId;

    @BeforeEach
    void setUp() {
        branchId = UUID.randomUUID();
        menuId = UUID.randomUUID();
    }

    @Test
    void testCreateMenu() {
        CreateMenuRequestDTO req = CreateMenuRequestDTO.builder()
                .name("Menú Noche")
                .isActive(true)
                .startTime(LocalTime.of(19, 0))
                .endTime(LocalTime.of(2, 0))
                .build();

        MenuDTO dto = MenuDTO.builder()
                .id(menuId)
                .branchId(branchId)
                .name("Menú Noche")
                .isActive(true)
                .build();

        when(menuService.createMenu(eq(branchId), eq(req))).thenReturn(dto);

        ResponseEntity<MenuDTO> response = menuController.createMenu(branchId, req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Menú Noche", response.getBody().getName());
    }

    @Test
    void testAddSection() {
        CreateMenuSectionRequestDTO req = CreateMenuSectionRequestDTO.builder()
                .name("Postres")
                .orderIndex(3)
                .build();

        MenuSectionDTO sectionDTO = MenuSectionDTO.builder()
                .id(UUID.randomUUID())
                .menuId(menuId)
                .name("Postres")
                .orderIndex(3)
                .build();

        when(menuService.addSection(eq(branchId), eq(menuId), eq(req))).thenReturn(sectionDTO);

        ResponseEntity<MenuSectionDTO> response = menuController.addSection(branchId, menuId, req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Postres", response.getBody().getName());
    }

    @Test
    void testGetActiveMenus() {
        MenuDTO dto = MenuDTO.builder()
                .id(menuId)
                .name("Menú Activo")
                .isCurrentlyAvailable(true)
                .build();

        when(menuService.getActiveMenusByBranch(branchId)).thenReturn(List.of(dto));

        ResponseEntity<List<MenuDTO>> response = menuController.getActiveMenus(branchId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Menú Activo", response.getBody().get(0).getName());
    }
}
