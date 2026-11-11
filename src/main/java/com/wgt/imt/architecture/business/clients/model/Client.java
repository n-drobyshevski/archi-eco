package com.wgt.imt.architecture.business.clients.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Modèle métier représentant un client, personne physique pouvant louer des véhicules.
 *
 * Ces attributs sont fortement typés et validés pour garantir l'intégrité des données.
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class Client {
    /**
     * Pattern de validation pour les noms : lettres, tirets et espaces uniquement, entre 1 et 250 caractères
     */
    private static final String NAME_PATTERN = "^[a-zA-Z- ]{1,250}$";

    /**
     * Pattern de validation pour le numéro de permis : lettres majuscules et chiffres, entre 6 et 20 caractères
     */
    private static final String LICENSE_PATTERN = "^[A-Z0-9]{6,20}$";

    /**
     * Identifiant unique du client, généré automatiquement
     */
    @Builder.Default
    @NotNull(message = "L'identifiant ne peut pas être nul")
    private final UUID identifier = UUID.randomUUID();

    /**
     * Nom de famille du client
     */
    @NotNull(message = "Le nom ne peut pas être nul")
    @Pattern(regexp = NAME_PATTERN, message = "Le nom n'est pas valide : il doit être composé uniquement de lettre, de tiret et d'espace et doit faire entre 1 et 250 caractères")
    private final String lastname;

    /**
     * Prénom du client
     */
    @NotNull(message = "Le prenom ne peut pas être nul")
    @Pattern(regexp = NAME_PATTERN, message = "Le prenom n'est pas valide : il doit être composé uniquement de lettre, de tiret et d'espace et doit faire entre 1 et 250 caractères")
    private final String firstname;

    /**
     * Date de naissance du client
     */
    @NotNull(message = "La date de naissance ne peut pas être nulle (format attendu : yyyy-MM-dd)")
    @Past(message = "La date de naissance doit être dans le passé")
    private final LocalDate birthdate;

    /**
     * Numéro de permis de conduire du client
     */
    @NotNull(message = "Le numéro de permis ne peut pas être nul")
    @Pattern(regexp = LICENSE_PATTERN, message = "Le numéro de permis n'est pas valide : il doit être composé de lettres majuscules et de chiffres et doit faire entre 6 et 20 caractères")
    private final String licenseNumber;

    /**
     * Adresse postale du client
     */
    @Valid
    @NotNull(message = "L'adresse ne peut pas être nulle")
    private final Adresse address;
}
