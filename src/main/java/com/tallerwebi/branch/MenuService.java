package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;

import java.util.List;
import java.util.UUID;

public interface MenuService {

    MenuDTO createMenu(UUID branchId, CreateMenuRequestDTO request);

    MenuDTO updateMenu(UUID branchId, UUID menuId, UpdateMenuRequestDTO request);

    void deleteMenu(UUID branchId, UUID menuId);

    MenuSectionDTO addSection(UUID branchId, UUID menuId, CreateMenuSectionRequestDTO request);

    MenuSectionDTO updateSection(UUID branchId, UUID menuId, UUID sectionId, UpdateMenuSectionRequestDTO request);

    void deleteSection(UUID branchId, UUID menuId, UUID sectionId);

    MenuItemDTO addMenuItem(UUID branchId, UUID menuId, UUID sectionId, CreateMenuItemRequestDTO request);

    MenuItemDTO updateMenuItem(UUID branchId, UUID menuId, UUID sectionId, UUID itemId, UpdateMenuItemRequestDTO request);

    void deleteMenuItem(UUID branchId, UUID menuId, UUID sectionId, UUID itemId);

    MenuItemDTO updateStock(UUID branchId, UUID itemId, UpdateStockRequestDTO request);

    List<MenuDTO> getMenusByBranch(UUID branchId);

    List<MenuDTO> getActiveMenusByBranch(UUID branchId);

    MenuDTO getCurrentlyActiveMenu(UUID branchId);

    MenuDTO getMenuById(UUID menuId);
}
