package com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities;


import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "contrats")
public class ContratEntity {
    /**
     * Identifiant unique du contrat
     */
    @Id
    private String identifier;

    /**
     * Identifiant du client qui loue le véhicule
     */
    private String clientIdentifier;

    /**
     * Identifiant du véhicule loué
     */
    private String vehiculeIdentifier;

    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDate returnDate;

    /**
     * état du contrat au format String
     */
    private String etat;


}
