package com.tallerwebi.reservation;

import com.tallerwebi.branch.Branch;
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
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "party_size")
    private Integer partySize;

    @Column(name = "reservation_date_time")
    private LocalDateTime reservationDateTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ReservationStatus status;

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

    // Compatibility getters & setters
    public Integer getCantidadPersonas() { return partySize; }
    public void setCantidadPersonas(Integer partySize) { this.partySize = partySize; }

    public LocalDateTime getFechaHora() { return reservationDateTime; }
    public void setFechaHora(LocalDateTime reservationDateTime) { this.reservationDateTime = reservationDateTime; }

    public Customer getCliente() { return customer; }
    public void setCliente(Customer customer) { this.customer = customer; }

    public Branch getSucursal() { return branch; }
    public void setSucursal(Branch branch) { this.branch = branch; }
}
