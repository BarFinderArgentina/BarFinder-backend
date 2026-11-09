package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.*;

import java.util.List;
import java.util.UUID;

public interface BranchService {

    BranchResponseDTO createBranch(BranchRequestDTO request, String ownerEmail);

    List<BranchResponseDTO> getBranches(String ownerEmail);

    BranchResponseDTO editBranch(UUID id, BranchRequestDTO request, String ownerEmail);

    List<MenuItemResponseDTO> getMenuForEditing(UUID branchId, String ownerEmail);

    void saveBranchMenu(UUID branchId, MenuEditRequestDTO request, String ownerEmail);

    List<ItemSearchResultDTO> searchByProductOrderedByRating(String query);

    MenuItemResponseDTO updateOutOfStockStatus(UUID menuItemId, boolean outOfStock, String userEmail);

    ManagerValidationResponseDTO validateManagerRole(String userEmail);

    List<MenuItemResponseDTO> getActiveMenuForManager(String managerEmail);

    List<MenuItemResponseDTO> getBranchMenu(UUID branchId);
}
