package com.wgt.imt.architecture.business.contrats.model;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Modèle métier représentant un contrat de location, il lie un client à un véhicule sur une période.
 * Le contrat ne référence le client et le véhicule que par leur identifiant pour garder les domaines indépendants.
 *
 * Ces attributs sont fortement typés et validés pour garantir l'intégrité des données.
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class Contrat {
    /**
     * Identifiant unique du contrat, généré automatiquement
     */
    @Builder.Default
    @NotNull(message = "L'identifiant ne peut pas être nul")
    private final UUID identifier = UUID.randomUUID();

    /**
     * Identifiant du client qui loue le véhicule
     */
    @NotNull(message = "L'identifiant du client ne peut pas être nul")
    private final UUID clientIdentifier;

    /**
     * Identifiant du véhicule loué
     */
    @NotNull(message = "L'identifiant du véhicule ne peut pas être nul")
    private final UUID vehiculeIdentifier;

    /**
     * Date de début de la location
     */
    @NotNull(message = "La date de début ne peut pas être nulle (format attendu : yyyy-MM-dd)")
    private final LocalDate startDate;

    /**
     * Date de fin prévue de la location
     */
    @NotNull(message = "La date de fin ne peut pas être nulle (format attendu : yyyy-MM-dd)")
    private final LocalDate endDate;

    /**
     * Date de retour effective du véhicule, nulle tant que le véhicule n'est pas rendu
     */
    private final LocalDate returnDate;

    /**
     * État du contrat, un contrat est créé en attente
     */
    @Builder.Default
    @NotNull(message = "L'état ne peut pas être nul")
    private final EtatContratEnum etat = EtatContratEnum.EN_ATTENTE;
}
