package com.wgt.imt.architecture.business.common.model;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Énumération représentant les états possibles d'un véhicule du parc.
 * INCONNU est utilisé comme valeur par défaut pour les états non reconnus.
 */
public enum EtatVehiculeEnum {
    /**
     * Véhicule présent dans le parc et pouvant être loué
     */
    DISPONIBLE,

    /**
     * Véhicule actuellement loué par un client
     */
    EN_LOCATION,

    /**
     * Véhicule déclaré en panne, il ne peut pas être loué
     */
    EN_PANNE,

    /**
     * État inconnu ou invalide (non acceptable pour la création/modification)
     */
    INCONNU;

    /**
     * Chaîne de caractères listant les valeurs acceptables (exclut INCONNU)
     */
    public static final String ACCEPTABLE_VALUES = Set.of(DISPONIBLE, EN_LOCATION, EN_PANNE).stream().map(Enum::name).collect(Collectors.joining(", "));

    /**
     * Convertit une chaîne en EtatVehiculeEnum, retourne INCONNU si la valeur n'est pas reconnue.
     *
     * @param name le nom de l'état
     * @return l'énumération correspondante ou INCONNU
     */
    public static EtatVehiculeEnum fromOrDefault(final String name) {
        return EtatVehiculeEnum.from(name).orElse(EtatVehiculeEnum.INCONNU);
    }

    /**
     * Convertit une chaîne en EtatVehiculeEnum de manière sécurisée.
     *
     * @param name le nom de l'état
     * @return un Optional contenant l'énumération si valide, Optional.empty() sinon
     */
    public static Optional<EtatVehiculeEnum> from(final String name) {
        try {
            return Optional.ofNullable(name)
                           .map(EtatVehiculeEnum::valueOf);
        } catch (final IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
