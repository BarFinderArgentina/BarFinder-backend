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

    @Enumerated(EnumType.STRING)
    @Column(name = "establishment_type", nullable = false)
    @Builder.Default
    private EstablishmentType establishmentType = EstablishmentType.BAR;

    @Column(name = "capacity")
    private Long capacity;

    @Column(name = "accepts_reservations")
    private Boolean acceptsReservations;

    @Column(name = "reservation_tolerance_minutes")
    private Integer reservationToleranceMinutes;

    @Column(name = "qr_token", unique = true)
    private String qrToken;

    /**
     * Logical deletion flag. A deleted branch is hidden from every listing, search and
     * check-in flow, while its visits, reviews and reservations are preserved for history.
     */
    @Column(name = "deleted", nullable = false, columnDefinition = "boolean default false")
    @Builder.Default
    private Boolean deleted = false;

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
}
