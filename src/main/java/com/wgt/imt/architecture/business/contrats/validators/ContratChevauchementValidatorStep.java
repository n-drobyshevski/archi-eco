package com.wgt.imt.architecture.business.contrats.validators;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import lombok.AllArgsConstructor;

import java.util.Optional;
import java.util.Set;

/**
 * Validateur de disponibilité d'un véhicule sur une période.
 * Un véhicule ne peut être loué que par un seul client sur une période donnée :
 * la période du contrat ne doit chevaucher aucun autre contrat actif du même véhicule.
 */
@AllArgsConstructor
public class    ContratChevauchementValidatorStep extends AbstractValidatorStep<Contrat> {
    /**
     * Service d'accès à la base de données pour les clients
     */
    protected ContratsBddService service;
    private static final Set<EtatContratEnum> ETATS_ACTIFS = Set.of(EtatContratEnum.EN_ATTENTE, EtatContratEnum.EN_COURS, EtatContratEnum.EN_RETARD);

    /**
     * Vérifie que le client du contrat existe.
     *
     * @param toValidate le contrat à valider
     * @throws ConflictValidationException si la période chevauche un autre contra
     */
    @Override
    public void check(final Contrat toValidate) throws ConflictValidationException {
        final Optional<Contrat> conflit = this.service.getAllByVehicule(toValidate.getVehiculeIdentifier())
                .stream()
                .filter(autre -> !autre.getIdentifier().equals(toValidate.getIdentifier()))
                .filter(autre -> ETATS_ACTIFS.contains(autre.getEtat()))
                .filter(autre -> this.seChevauchent(toValidate, autre))
                .findFirst();
        if (conflit.isPresent()) {
            throw new ConflictValidationException(String.format("Le véhicule %s est déjà loué du %s au %s", toValidate.getVehiculeIdentifier(), conflit.get().getStartDate(), conflit.get().getEndDate()));
        }

    }

    /**
     * Détermine si les périodes de deux contrats se chevauchent (bornes incluses).
     *  @param a le premier contrat
     *  @param b le second contrat
     *  @return true si les deux périodes ont au moins un jour en commun
     */
    private boolean seChevauchent(final Contrat a, final Contrat b) {
        return !a.getStartDate().isAfter(b.getEndDate())
                && !b.getStartDate().isAfter(a.getEndDate());
    }
}