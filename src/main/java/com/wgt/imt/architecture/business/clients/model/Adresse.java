package com.wgt.imt.architecture.business.clients.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

/**
 * Objet valeur représentant l'adresse postale d'un client.
 * Il n'a pas d'identifiant propre, deux adresses aux mêmes valeurs sont égales.
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class Adresse {
    /**
     * Numéro et nom de la voie
     */
    @NotBlank(message = "La rue ne peut pas être vide")
    private final String street;

    /**
     * Code postal (5 chiffres)
     */
    @NotNull(message = "Le code postal ne peut pas être nul")
    @Pattern(regexp = "^[0-9]{5}$", message = "Le code postal n'est pas valide : il doit être composé de 5 chiffres")
    private final String zipCode;

    /**
     * Ville
     */
    @NotBlank(message = "La ville ne peut pas être vide")
    private final String city;

    /**
     * Pays
     */
    @Builder.Default
    @NotBlank(message = "Le pays ne peut pas être vide")
    private final String country = "France";
}
