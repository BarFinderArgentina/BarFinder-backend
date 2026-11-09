package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.CreateMenuRequestDTO;
import com.tallerwebi.branch.dto.CreateMenuSectionRequestDTO;
import com.tallerwebi.branch.dto.MenuDTO;
import com.tallerwebi.branch.dto.MenuSectionDTO;

import java.util.List;
import java.util.UUID;

public interface MenuService {

    MenuDTO createMenu(UUID branchId, CreateMenuRequestDTO request);

    MenuSectionDTO addSection(UUID branchId, UUID menuId, CreateMenuSectionRequestDTO request);

    List<MenuDTO> getMenusByBranch(UUID branchId);

    List<MenuDTO> getActiveMenusByBranch(UUID branchId);

    MenuDTO getCurrentlyActiveMenu(UUID branchId);

    MenuDTO getMenuById(UUID menuId);
}
