package com.wgt.imt.architecture.business.vehicules.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import lombok.AllArgsConstructor;

import java.util.Set;

/**
 * Validateur de la suppression d'un véhicule.
 * Vérifie qu'aucun contrat en attente, en cours ou en retard ne concerne le véhicule.
 */
@AllArgsConstructor
public class VehiculeSansContratActifValidatorStep extends AbstractValidatorStep<Vehicule> {
    /**
     * États d'un contrat qui empêchent de supprimer son véhicule
     */
    private static final Set<EtatContratEnum> ETATS_ACTIFS = Set.of(EtatContratEnum.EN_ATTENTE, EtatContratEnum.EN_COURS, EtatContratEnum.EN_RETARD);

    /**
     * Service d'accès à la base de données pour les contrats
     */
    protected ContratsBddService service;

    /**
     * Vérifie que le véhicule n'a aucun contrat actif.
     *
     * @param toValidate le véhicule à supprimer
     * @throws ConflictValidationException si un contrat actif existe pour ce véhicule
     */
    @Override
    public void check(final Vehicule toValidate) throws ConflictValidationException {
        if (this.service.getAllByVehicule(toValidate.getIdentifier()).stream().anyMatch(contrat -> ETATS_ACTIFS.contains(contrat.getEtat()))) {
            throw new ConflictValidationException(String.format("Le véhicule %s ne peut pas être supprimé : il a un contrat en attente, en cours ou en retard", toValidate.getIdentifier()));
        }
    }
}
