package com.tallerwebi.visit;

import com.tallerwebi.branch.Branch;
import com.tallerwebi.reservation.Reservation;
import com.tallerwebi.user.Customer;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "visit")
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "origin")
    private VisitOrigin origin;

    @Column(name = "visit_date")
    private LocalDateTime visitDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private VisitStatus status;

    @Column(name = "penalty_applied")
    private Boolean penaltyApplied;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = true)
    private Reservation reservation;

    // Compatibility getters & setters
    public Customer getCliente() { return customer; }
    public void setCliente(Customer customer) { this.customer = customer; }

    public Branch getSucursal() { return branch; }
    public void setSucursal(Branch branch) { this.branch = branch; }

    public LocalDateTime getFecha() { return visitDate; }
    public void setFecha(LocalDateTime visitDate) { this.visitDate = visitDate; }
}
