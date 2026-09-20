package com.tallerwebi.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "owner")
public class Owner extends User {

    @Column(name = "id_front_url")
    private String idFrontUrl;

    @Column(name = "id_back_url")
    private String idBackUrl;

    @Column(name = "cuit", unique = true)
    private String cuit;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "tax_status")
    private String taxStatus;

    @Column(name = "cbu")
    private String cbu;

    @Column(name = "bylaws_url")
    private String bylawsUrl;
}
