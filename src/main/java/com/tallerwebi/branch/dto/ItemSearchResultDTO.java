package com.tallerwebi.branch.dto;

import java.util.UUID;

public class ItemSearchResultDTO {
    private UUID branchId;
    private String branchName;
    private String productName;
    private Double price;

    public ItemSearchResultDTO() {}

    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }

    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}
