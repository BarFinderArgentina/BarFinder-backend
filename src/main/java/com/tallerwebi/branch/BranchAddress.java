package com.tallerwebi.branch;

import com.tallerwebi.shared.Address;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Branch specific physical address entity extending base Address.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "branch_address")
public class BranchAddress extends Address {

    @OneToOne(mappedBy = "address")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Branch branch;
}
