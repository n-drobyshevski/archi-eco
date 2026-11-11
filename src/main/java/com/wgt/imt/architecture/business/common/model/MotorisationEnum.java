package com.wgt.imt.architecture.business.common.model;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Énumération représentant les motorisations possibles d'un véhicule.
 * INCONNU est utilisé comme valeur par défaut pour les motorisations non reconnues.
 */
public enum MotorisationEnum {
    /**
     * Moteur essence
     */
    ESSENCE,

    /**
     * Moteur diesel
     */
    DIESEL,

    /**
     * Motorisation hybride (thermique et électrique)
     */
    HYBRIDE,

    /**
     * Motorisation 100% électrique
     */
    ELECTRIQUE,

    /**
     * Motorisation inconnue ou invalide (non acceptable pour la création/modification)
     */
    INCONNU;

    /**
     * Chaîne de caractères listant les valeurs acceptables (exclut INCONNU)
     */
    public static final String ACCEPTABLE_VALUES = Set.of(ESSENCE, DIESEL, HYBRIDE, ELECTRIQUE).stream().map(Enum::name).collect(Collectors.joining(", "));

    /**
     * Convertit une chaîne en MotorisationEnum, retourne INCONNU si la valeur n'est pas reconnue.
     *
     * @param name le nom de la motorisation
     * @return l'énumération correspondante ou INCONNU
     */
    public static MotorisationEnum fromOrDefault(final String name) {
        return MotorisationEnum.from(name).orElse(MotorisationEnum.INCONNU);
    }

    /**
     * Convertit une chaîne en MotorisationEnum de manière sécurisée.
     *
     * @param name le nom de la motorisation
     * @return un Optional contenant l'énumération si valide, Optional.empty() sinon
     */
    public static Optional<MotorisationEnum> from(final String name) {
        try {
            return Optional.ofNullable(name)
                           .map(MotorisationEnum::valueOf);
        } catch (final IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
