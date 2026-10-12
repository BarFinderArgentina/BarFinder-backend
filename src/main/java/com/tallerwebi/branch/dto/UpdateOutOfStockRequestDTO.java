package com.tallerwebi.branch.dto;

public class UpdateOutOfStockRequestDTO {
    private Boolean outOfStock;

    public UpdateOutOfStockRequestDTO() {}

    public UpdateOutOfStockRequestDTO(Boolean outOfStock) {
        this.outOfStock = outOfStock;
    }

    public Boolean getOutOfStock() { return outOfStock; }
    public void setOutOfStock(Boolean outOfStock) { this.outOfStock = outOfStock; }
    public Boolean getAgotado() { return outOfStock; }
    public void setAgotado(Boolean outOfStock) { this.outOfStock = outOfStock; }
}
