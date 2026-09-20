package com.tallerwebi.branch;

import com.tallerwebi.brand.Brand;
import com.tallerwebi.user.Manager;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "branch")
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "capacity")
    private Long capacity;

    @Column(name = "accepts_reservations")
    private Boolean acceptsReservations;

    @Column(name = "reservation_tolerance_minutes")
    private Integer reservationToleranceMinutes;

    @Column(name = "qr_token", unique = true)
    private String qrToken;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "branch_vibe_tag", joinColumns = @JoinColumn(name = "branch_id"))
    @Column(name = "vibe_tag")
    @Builder.Default
    private List<String> vibeTags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Manager manager;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private BranchAddress address;

    // Backward compatibility helpers
    public String getNombre() { return name; }
    public void setNombre(String name) { this.name = name; }

    public Brand getLocal() { return brand; }
    public void setLocal(Brand brand) { this.brand = brand; }

    public Manager getEncargado() { return manager; }
    public void setEncargado(Manager manager) { this.manager = manager; }

    public BranchAddress getDireccion() { return address; }
    public void setDireccion(BranchAddress address) { this.address = address; }
}
