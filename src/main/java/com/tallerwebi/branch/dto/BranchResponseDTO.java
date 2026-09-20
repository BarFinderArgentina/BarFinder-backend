package com.tallerwebi.branch.dto;

import java.util.List;
import java.util.UUID;

public class BranchResponseDTO {
    private UUID id;
    private String name;
    private Long capacity;
    private Boolean acceptsReservations;
    private Integer reservationToleranceMinutes;
    private String qrToken;
    private List<String> vibeTags;
    private UUID brandId;
    private String brandName;
    private String managerEmail;
    private String addressText;
    private String locality;
    private double latitude;
    private double longitude;

    public BranchResponseDTO() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNombre() { return name; }
    public void setNombre(String name) { this.name = name; }

    public Long getCapacity() { return capacity; }
    public void setCapacity(Long capacity) { this.capacity = capacity; }

    public Boolean getAcceptsReservations() { return acceptsReservations; }
    public void setAcceptsReservations(Boolean acceptsReservations) { this.acceptsReservations = acceptsReservations; }

    public Integer getReservationToleranceMinutes() { return reservationToleranceMinutes; }
    public void setReservationToleranceMinutes(Integer reservationToleranceMinutes) { this.reservationToleranceMinutes = reservationToleranceMinutes; }

    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }

    public List<String> getVibeTags() { return vibeTags; }
    public void setVibeTags(List<String> vibeTags) { this.vibeTags = vibeTags; }

    public UUID getBrandId() { return brandId; }
    public void setBrandId(UUID brandId) { this.brandId = brandId; }
    public UUID getLocalId() { return brandId; }
    public void setLocalId(UUID brandId) { this.brandId = brandId; }

    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }

    public String getManagerEmail() { return managerEmail; }
    public void setManagerEmail(String managerEmail) { this.managerEmail = managerEmail; }
    public String getEncargadoEmail() { return managerEmail; }
    public void setEncargadoEmail(String managerEmail) { this.managerEmail = managerEmail; }

    public String getAddressText() { return addressText; }
    public void setAddressText(String addressText) { this.addressText = addressText; }

    public String getLocality() { return locality; }
    public void setLocality(String locality) { this.locality = locality; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}
