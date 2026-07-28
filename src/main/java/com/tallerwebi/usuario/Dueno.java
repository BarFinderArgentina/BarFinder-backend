package com.tallerwebi.usuario;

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
@Table(name = "dueno")
public class Dueno extends Usuario {

    @Column(name = "dni_frente_url")
    private String dniFrenteUrl;

    @Column(name = "dni_dorso_url")
    private String dniDorsoUrl;

    @Column(name = "cuit", unique = true)
    private String cuit;

    @Column(name = "razon_social")
    private String razonSocial;

    @Column(name = "condicion_fiscal")
    private String condicionFiscal;

    @Column(name = "cbu")
    private String cbu;

    @Column(name = "estatuto_url")
    private String estatutoUrl;
}
