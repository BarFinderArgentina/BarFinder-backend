package com.tallerwebi.branch.dto;

import java.util.UUID;

public class ManagerValidationResponseDTO {
    private boolean isManager;
    private UUID branchId;
    private String branchName;

    public ManagerValidationResponseDTO() {}

    public ManagerValidationResponseDTO(boolean isManager, UUID branchId, String branchName) {
        this.isManager = isManager;
        this.branchId = branchId;
        this.branchName = branchName;
    }

    public boolean isManager() { return isManager; }
    public void setManager(boolean isManager) { this.isManager = isManager; }
    public boolean isEsEncargado() { return isManager; }

    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }
    public UUID getSucursalId() { return branchId; }

    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public String getNombreSucursal() { return branchName; }
}
