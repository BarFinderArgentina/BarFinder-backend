package com.tallerwebi.branch.dto;

import com.tallerwebi.branch.EstablishmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public class BranchRequestDTO {

    @NotBlank(message = "El nombre de la sucursal es obligatorio")
    private String name;

    private EstablishmentType establishmentType;

    @NotNull(message = "La capacidad es obligatoria")
    @Positive(message = "La capacidad debe ser mayor a cero")
    private Long capacity;

    private Boolean acceptsReservations;
    private Integer reservationToleranceMinutes;
    private List<String> vibeTags;

    @NotBlank(message = "La dirección es obligatoria")
    private String addressText;

    @NotBlank(message = "La localidad es obligatoria")
    private String locality;

    private double latitude;
    private double longitude;

    public BranchRequestDTO() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNombre() { return name; }
    public void setNombre(String name) { this.name = name; }

    public EstablishmentType getEstablishmentType() { return establishmentType; }
    public void setEstablishmentType(EstablishmentType establishmentType) { this.establishmentType = establishmentType; }

    public Long getCapacity() { return capacity; }
    public void setCapacity(Long capacity) { this.capacity = capacity; }
    public Long getCapacidad() { return capacity; }
    public void setCapacidad(Long capacity) { this.capacity = capacity; }

    public Boolean getAcceptsReservations() { return acceptsReservations; }
    public void setAcceptsReservations(Boolean acceptsReservations) { this.acceptsReservations = acceptsReservations; }
    public Boolean getAceptaReservas() { return acceptsReservations; }
    public void setAceptaReservas(Boolean acceptsReservations) { this.acceptsReservations = acceptsReservations; }

    public Integer getReservationToleranceMinutes() { return reservationToleranceMinutes; }
    public void setReservationToleranceMinutes(Integer reservationToleranceMinutes) { this.reservationToleranceMinutes = reservationToleranceMinutes; }
    public Integer getToleranciaReservaMinutos() { return reservationToleranceMinutes; }
    public void setToleranciaReservaMinutos(Integer reservationToleranceMinutes) { this.reservationToleranceMinutes = reservationToleranceMinutes; }

    public List<String> getVibeTags() { return vibeTags; }
    public void setVibeTags(List<String> vibeTags) { this.vibeTags = vibeTags; }

    public String getAddressText() { return addressText; }
    public void setAddressText(String addressText) { this.addressText = addressText; }
    public String getDireccionTexto() { return addressText; }
    public void setDireccionTexto(String addressText) { this.addressText = addressText; }

    public String getLocality() { return locality; }
    public void setLocality(String locality) { this.locality = locality; }
    public String getLocalidad() { return locality; }
    public void setLocalidad(String locality) { this.locality = locality; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLatitud() { return latitude; }
    public void setLatitud(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public double getLongitud() { return longitude; }
    public void setLongitud(double longitude) { this.longitude = longitude; }
}
