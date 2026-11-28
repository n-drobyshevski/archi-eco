package com.wgt.imt.architecture.business.common.model;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Énumération représentant les états possibles d'un contrat de location.
 * INCONNU est utilisé comme valeur par défaut pour les états non reconnus.
 */
public enum EtatContratEnum {
    /**
     * Contrat créé, la location n'a pas encore démarré
     */
    EN_ATTENTE,

    /**
     * Location démarrée, le véhicule est chez le client
     */
    EN_COURS,

    /**
     * Véhicule rendu, la location est terminée
     */
    TERMINE,

    /**
     * Date de fin dépassée sans retour du véhicule
     */
    EN_RETARD,

    /**
     * Contrat annulé (à la demande, suite à une panne ou à un retard bloquant)
     */
    ANNULE,

    /**
     * État inconnu ou invalide (non acceptable pour la création/modification)
     */
    INCONNU;

    /**
     * Chaîne de caractères listant les valeurs acceptables (exclut INCONNU)
     */
    public static final String ACCEPTABLE_VALUES = Set.of(EN_ATTENTE, EN_COURS, TERMINE, EN_RETARD, ANNULE).stream().map(Enum::name).collect(Collectors.joining(", "));

    /**
     * Convertit une chaîne en EtatContratEnum, retourne INCONNU si la valeur n'est pas reconnue.
     *
     * @param name le nom de l'état
     * @return l'énumération correspondante ou INCONNU
     */
    public static EtatContratEnum fromOrDefault(final String name) {
        return EtatContratEnum.from(name).orElse(EtatContratEnum.INCONNU);
    }

    /**
     * Convertit une chaîne en EtatContratEnum de manière sécurisée.
     *
     * @param name le nom de l'état
     * @return un Optional contenant l'énumération si valide, Optional.empty() sinon
     */
    public static Optional<EtatContratEnum> from(final String name) {
        try {
            return Optional.ofNullable(name)
                           .map(EtatContratEnum::valueOf);
        } catch (final IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Indique si un contrat dans cet état peut passer dans l'état cible
     *
     * @param cible l'état visé
     * @return true si la transition est autorisée, false sinon
     */
    public boolean peutPasserA(final EtatContratEnum cible) {
        return switch (this) {
            case EN_ATTENTE -> cible == EN_COURS || cible == ANNULE;
            case EN_COURS -> cible == TERMINE || cible == EN_RETARD;
            case EN_RETARD -> cible == TERMINE;
            default -> false;   // TERMINE, ANNULE, INCONNU : états finaux
        };
    }
}
