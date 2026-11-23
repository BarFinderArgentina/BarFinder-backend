package com.tallerwebi.branch;

import com.tallerwebi.branch.dto.AssignManagerRequestDTO;
import com.tallerwebi.branch.dto.BranchRequestDTO;
import com.tallerwebi.branch.dto.BranchResponseDTO;

import java.util.List;
import java.util.UUID;

public interface BranchService {

    BranchResponseDTO createBranch(BranchRequestDTO request, String ownerEmail);

    List<BranchResponseDTO> getBranches(String ownerEmail);

    BranchResponseDTO editBranch(UUID id, BranchRequestDTO request, String ownerEmail);

    BranchResponseDTO assignManager(UUID id, AssignManagerRequestDTO request, String ownerEmail);

    void removeManager(UUID id, String ownerEmail);
}
