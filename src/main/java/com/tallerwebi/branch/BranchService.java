package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.AssignManagerRequestDTO;
import com.tallerwebi.branch.dto.BranchRequestDTO;
import com.tallerwebi.branch.dto.BranchResponseDTO;
import com.tallerwebi.branch.dto.PublicBranchResponseDTO;

import java.util.List;
import java.util.UUID;

public interface BranchService {

    BranchResponseDTO createBranch(BranchRequestDTO request, String ownerEmail);

    List<BranchResponseDTO> getBranches(String ownerEmail);

    /**
     * Public, PII-free profile of a non-deleted branch (no qrToken, no managerEmail).
     */
    PublicBranchResponseDTO getPublicBranchById(UUID id);

    BranchResponseDTO editBranch(UUID id, BranchRequestDTO request, String ownerEmail);

    /**
     * Logical deletion of a branch. Blocked (409) while it has future PENDING/CONFIRMED reservations.
     * Unassigns the manager and logically deletes its menus and items; visits and reviews are preserved.
     */
    void deleteBranch(UUID id, String ownerEmail);

    BranchResponseDTO assignManager(UUID id, AssignManagerRequestDTO request, String ownerEmail);

    void removeManager(UUID id, String ownerEmail);
}
