package com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Document MongoDB embarqué représentant l'adresse d'un client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdresseEntity {

    /**
     * Numéro et nom de la voie
     */
    private String street;

    /**
     * Code postal
     */
    private String zipCode;

    /**
     * Ville
     */
    private String city;

    /**
     * Pays
     */
    private String country;
}
