package com.wgt.imt.architecture.business.vehicules.model;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.common.model.MotorisationEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Modèle métier représentant un véhicule du parc, c'est ce que l'on met en location.
 *
 * Ces attributs sont fortement typés et validés pour garantir l'intégrité des données.
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class Vehicule {
    /**
     * Pattern de validation pour l'immatriculation au format SIV (ex : AB-123-CD)
     */
    private static final String REGISTRATION_PATTERN = "^[A-Z]{2}-[0-9]{3}-[A-Z]{2}$";

    /**
     * Identifiant unique du véhicule, généré automatiquement
     */
    @Builder.Default
    @NotNull(message = "L'identifiant ne peut pas être nul")
    private final UUID identifier = UUID.randomUUID();

    /**
     * Marque du véhicule
     */
    @NotBlank(message = "La marque ne peut pas être vide")
    private final String brand;

    /**
     * Modèle du véhicule
     */
    @NotBlank(message = "Le modèle ne peut pas être vide")
    private final String model;

    /**
     * Motorisation du véhicule
     */
    @NotNull(message = "La motorisation ne peut pas être nulle")
    private final MotorisationEnum motorisation;

    /**
     * Couleur du véhicule
     */
    @NotBlank(message = "La couleur ne peut pas être vide")
    private final String color;

    /**
     * Numéro d'immatriculation, unique dans le parc
     */
    @NotNull(message = "L'immatriculation ne peut pas être nulle")
    @Pattern(regexp = REGISTRATION_PATTERN, message = "L'immatriculation n'est pas valide : format attendu AB-123-CD")
    private final String registration;

    /**
     * Date d'acquisition du véhicule par l'agence
     */
    @NotNull(message = "La date d'acquisition ne peut pas être nulle (format attendu : yyyy-MM-dd)")
    @PastOrPresent(message = "La date d'acquisition ne peut pas être dans le futur")
    private final LocalDate acquisitionDate;

    /**
     * État du véhicule, un véhicule entre dans le parc disponible
     */
    @Builder.Default
    @NotNull(message = "L'état ne peut pas être nul")
    private final EtatVehiculeEnum etat = EtatVehiculeEnum.DISPONIBLE;
}
